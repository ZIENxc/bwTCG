package com.tcg.activity.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.tcg.activity.dto.PrizeDTO;
import com.tcg.activity.entity.LotteryPrize;
import com.tcg.activity.entity.LotteryRecord;
import com.tcg.activity.enums.LotteryRecordStatus;
import com.tcg.activity.enums.PrizeLevel;
import com.tcg.activity.mapper.ActivityPrizeMapper;
import com.tcg.activity.mapper.ActivityMapper;
import com.tcg.activity.mapper.LotteryPrizeMapper;
import com.tcg.activity.mapper.LotteryRecordMapper;
import com.tcg.activity.mapper.MatchRecordMapper;
import com.tcg.activity.service.LotteryService;
import com.tcg.activity.vo.LotteryEligibilityVO;
import com.tcg.activity.vo.LotteryRecordVO;
import com.tcg.activity.vo.PrizeVO;
import com.tcg.activity.vo.WinnerVO;
import com.tcg.common.entity.Activity;
import com.tcg.common.entity.Enrollment;
import com.tcg.common.enums.ActivityStatus;
import com.tcg.common.exception.BusinessException;
import com.tcg.common.messaging.DomainEvent;
import com.tcg.common.messaging.DomainEventPublisher;
import com.tcg.common.messaging.DomainEventTypes;
import com.tcg.common.result.ResultCode;
import com.tcg.activity.service.ActivityService;
import com.tcg.activity.service.EnrollmentService;
import com.tcg.common.vo.UserInfoVO;
import com.tcg.user.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 抽奖服务实现类
 * 支持「报名+统一开奖」模式：
 * 1. 用户达标后报名抽奖（仅记录报名）
 * 2. 商家统一开奖（从报名用户中随机抽取中奖者）
 *
 * @author TCG Team
 * @version 2.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class LotteryServiceImpl implements LotteryService {

    private final LotteryPrizeMapper prizeMapper;
    private final LotteryRecordMapper recordMapper;
    private final ActivityPrizeMapper activityPrizeMapper;
    private final MatchRecordMapper matchRecordMapper;
    private final ActivityService activityService;
    private final EnrollmentService enrollmentService;
    private final UserService userService;
    private final ActivityMapper activityMapper;
    private final DomainEventPublisher eventPublisher;

    @Override
    public List<PrizeVO> getPrizesByActivity(Long activityId) {
        List<LotteryPrize> prizes = prizeMapper.selectDisplayByActivityId(activityId);
        return prizes.stream().map(this::convertToPrizeVO).collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public LotteryEligibilityVO register(Long userId, Long activityId) {
        log.info("用户报名抽奖: userId={}, activityId={}", userId, activityId);

        // 1. 校验活动存在
        Activity activity = activityService.getActivityDetail(activityId);
        validateLotteryActivity(activity);

        // 2. 校验活动是否已开奖
        if (Integer.valueOf(1).equals(activity.getLotteryDrawn())) {
            throw new BusinessException(ResultCode.LOTTERY_ALREADY_DRAWN);
        }
        if (activity.getDrawTime() != null && !LocalDateTime.now().isBefore(activity.getDrawTime())) {
            throw new BusinessException(ResultCode.LOTTERY_ALREADY_DRAWN, "抽奖报名已截止");
        }
        validateLotteryWindow(activity);

        // 3. 根据活动类型校验参与条件
        // 抽奖活动(type=2)：无需报名活动，可直接参与抽奖
        // 赛事活动(type=1)：需要先报名活动
        if (Integer.valueOf(1).equals(activity.getType())) {
            Enrollment enrollment = enrollmentService.getByUserAndActivity(userId, activityId);
            if (enrollment == null || !Integer.valueOf(1).equals(enrollment.getPaymentStatus())) {
                throw new BusinessException(ResultCode.NOT_ENROLLED);
            }
        } else if (!Integer.valueOf(2).equals(activity.getType())) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "抽奖活动类型无效");
        }

        // 4. 校验比赛场次是否达标（仅当设置了门槛时）
        Integer requiredMatchCount = activity.getRequiredMatchCount();
        if (requiredMatchCount != null && requiredMatchCount > 0) {
            int currentMatchCount = matchRecordMapper.countUserLotteryQualifyingCount(userId);
            log.info("场次校验: userId={}, activityId={}, required={}, current={}",
                    userId, activityId, requiredMatchCount, currentMatchCount);
            if (currentMatchCount < requiredMatchCount) {
                throw new BusinessException(ResultCode.MATCH_COUNT_NOT_ENOUGH,
                        String.format("比赛场次不足，当前%d场，需要%d场", currentMatchCount, requiredMatchCount));
            }
        }

        // 5. 校验是否已报名抽奖(每个用户只能报名一次)
        int registerCount = recordMapper.countByUserAndActivityAndType(userId, activityId, 1);
        if (registerCount > 0) {
            throw new BusinessException(ResultCode.ALREADY_REGISTERED);
        }

        // 6. 校验活动有奖品
        List<LotteryPrize> prizes = prizeMapper.selectByActivityId(activityId);
        if (prizes.isEmpty()) {
            throw new BusinessException(ResultCode.NO_PRIZES);
        }

        // 7. 保存报名记录
        if (recordMapper.restoreCanceledRegistration(userId, activityId) == 0) {
            LotteryRecord record = new LotteryRecord();
            record.setActivityId(activityId);
            record.setUserId(userId);
            record.setType(1); // 报名记录
            record.setStatus(0); // 待开奖
            record.setEnrollTime(LocalDateTime.now());
            int inserted;
            try {
                inserted = recordMapper.insertRegistrationIfAbsent(userId, activityId);
            } catch (DuplicateKeyException e) {
                throw new BusinessException(ResultCode.ALREADY_REGISTERED);
            }
            if (inserted == 0 && recordMapper.countByUserAndActivityAndType(userId, activityId, 1) == 0) {
                // 兼容旧数据库/测试替身，正常数据库走上面的原子插入。
                recordMapper.insert(record);
            } else if (inserted == 0) {
                throw new BusinessException(ResultCode.ALREADY_REGISTERED);
            }
        }

        log.info("报名成功: userId={}, activityId={}", userId, activityId);

        return getEligibility(userId, activityId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public LotteryEligibilityVO cancelRegistration(Long userId, Long activityId) {
        Activity activity = activityService.getActivityDetail(activityId);
        validateLotteryActivity(activity);
        if (Integer.valueOf(1).equals(activity.getLotteryDrawn())) {
            throw new BusinessException(ResultCode.LOTTERY_ALREADY_DRAWN);
        }
        if (activity.getDrawTime() != null && !LocalDateTime.now().isBefore(activity.getDrawTime())) {
            throw new BusinessException(ResultCode.LOTTERY_ALREADY_DRAWN, "抽选报名已截止");
        }
        if (recordMapper.cancelPendingRegistration(userId, activityId) != 1) {
            throw new BusinessException(ResultCode.NOT_ENROLLED, "您尚未报名本次抽选");
        }
        return getEligibility(userId, activityId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public List<WinnerVO> openLottery(Long merchantId, Long activityId) {
        log.info("开始开奖: merchantId={}, activityId={}", merchantId, activityId);

        // 1. 校验活动存在且属于该商家
        Activity activity = activityService.getActivityDetail(activityId);
        if (activity == null || !java.util.Objects.equals(activity.getMerchantId(), merchantId)) {
            throw new BusinessException(ResultCode.ACTIVITY_NOT_EXIST);
        }
        if (!Integer.valueOf(2).equals(activity.getType())) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "只有抽奖活动可以执行统一开奖");
        }
        if (ActivityStatus.CANCELED.getCode().equals(activity.getStatus())) {
            throw new BusinessException(ResultCode.ACTIVITY_CANCELED);
        }
        if (activity.getDrawTime() != null && LocalDateTime.now().isBefore(activity.getDrawTime())) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "尚未到达开奖时间");
        }

        // 2. 校验活动是否已开奖
        if (Integer.valueOf(1).equals(activity.getLotteryDrawn())) {
            throw new BusinessException(ResultCode.LOTTERY_ALREADY_DRAWN);
        }

        // 兼容旧版小程序将直接抽奖活动写入通用报名表的数据。
        int syncedCount = recordMapper.syncDirectLotteryEnrollments(activityId);
        if (syncedCount > 0) {
            log.info("同步直接抽奖活动历史报名: activityId={}, count={}", activityId, syncedCount);
        }

        LocalDateTime winTime = LocalDateTime.now();
        if (activityMapper.claimLottery(merchantId, activityId, winTime) == 0) {
            throw new BusinessException(ResultCode.LOTTERY_ALREADY_DRAWN);
        }

        // 3. 查询所有报名用户
        List<LotteryRecord> registrations = recordMapper.selectByActivityAndType(activityId, 1);
        if (registrations.isEmpty()) {
            throw new BusinessException(ResultCode.NO_REGISTRATIONS);
        }

        // 4. 查询奖品列表（有库存的奖品）
        List<LotteryPrize> prizes = prizeMapper.selectByActivityId(activityId).stream()
                .filter(p -> p.getStock() != null && p.getStock() > 0)
                .collect(Collectors.toList());

        if (prizes.isEmpty()) {
            throw new BusinessException(ResultCode.NO_PRIZES);
        }

        // 5. 使用安全随机源无放回抽取中奖用户
        List<WinnerVO> winners = new ArrayList<>();
        Random random = new SecureRandom();

        List<LotteryRecord> shuffledRegistrations = new ArrayList<>(registrations);
        Collections.shuffle(shuffledRegistrations, random);
        long totalStock = prizes.stream()
                .map(LotteryPrize::getStock)
                .filter(Objects::nonNull)
                .filter(stock -> stock > 0)
                .mapToLong(Integer::longValue)
                .sum();
        int winnerCount = (int) Math.min(registrations.size(), totalStock);

        for (int index = 0; index < shuffledRegistrations.size(); index++) {
            LotteryRecord registration = shuffledRegistrations.get(index);
            if (index >= winnerCount) {
                registration.setStatus(LotteryRecordStatus.NOT_WON.getCode());
                recordMapper.updateById(registration);
                continue;
            }

            LotteryPrize wonPrize = selectPrize(prizes, random);
            if (wonPrize == null) {
                throw new BusinessException(ResultCode.NO_PRIZES, "奖品库存已发生变化，请重试");
            }

            // 更新原报名记录为中奖状态，并保存奖品快照
            registration.setType(2);
            registration.setStatus(LotteryRecordStatus.PENDING_CLAIM.getCode());
            registration.setPrizeId(wonPrize.getId());
            registration.setPrizeName(wonPrize.getName());
            registration.setPrizeImage(wonPrize.getImage());
            registration.setWinTime(winTime);
            recordMapper.updateById(registration);

            // 按活动维度原子扣减库存；奖品模板库存不受其他活动消耗影响
            if (activityPrizeMapper.decrementStock(activityId, wonPrize.getId()) == 0) {
                throw new BusinessException(ResultCode.NO_PRIZES, "奖品库存已发生变化，请重试");
            }
            wonPrize.setStock(wonPrize.getStock() - 1);

            winners.add(convertToWinnerVO(registration, wonPrize));
        }

        // 6. 同步内存状态；数据库状态已由开奖占位原子更新
        activity.setLotteryDrawn(1);
        activity.setStatus(ActivityStatus.FINISHED.getCode());
        activity.setDrawTime(winTime);

        log.info("开奖完成: activityId={}, 报名人数={}, 中奖人数={}",
                activityId, registrations.size(), winners.size());

        eventPublisher.publish(DomainEvent.create(DomainEventTypes.LOTTERY_DRAWN, "lottery",
                activityId, Map.of(
                        "activityId", activityId,
                        "merchantId", merchantId,
                        "registrationCount", registrations.size(),
                        "winnerCount", winners.size())));

        return winners;
    }

    @Override
    public List<WinnerVO> getWinners(Long activityId) {
        List<LotteryRecord> records = recordMapper.selectByActivityAndType(activityId, 2);

        // 批量获取用户信息
        Set<Long> userIds = records.stream()
                .map(LotteryRecord::getUserId)
                .collect(Collectors.toSet());

        Map<Long, UserInfoVO> userInfoMap = new HashMap<>();
        for (Long userId : userIds) {
            try {
                UserInfoVO userInfo = userService.getUserInfo(userId);
                if (userInfo != null) {
                    userInfoMap.put(userId, userInfo);
                }
            } catch (Exception e) {
                log.warn("获取用户信息失败: userId={}", userId);
            }
        }

        // 获取奖品信息
        Set<Long> prizeIds = records.stream()
                .map(LotteryRecord::getPrizeId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        Map<Long, LotteryPrize> prizeMap = new HashMap<>();
        for (Long prizeId : prizeIds) {
            LotteryPrize prize = prizeMapper.selectById(prizeId);
            if (prize != null) {
                prizeMap.put(prizeId, prize);
            }
        }

        return records.stream()
                .map(record -> {
                    WinnerVO vo = new WinnerVO();
                    vo.setRecordId(record.getId());
                    vo.setUserId(record.getUserId());
                    vo.setPrizeId(record.getPrizeId());
                    vo.setPrizeName(record.getPrizeName());
                    vo.setPrizeImage(record.getPrizeImage());
                    vo.setWinTime(record.getWinTime());
                    vo.setClaimStatus(Integer.valueOf(1).equals(record.getStatus()) ? 1 : 2);
                    vo.setClaimTime(record.getClaimTime());

                    // 填充用户信息
                    UserInfoVO userInfo = userInfoMap.get(record.getUserId());
                    if (userInfo != null) {
                        vo.setUsername(userInfo.getNickname());
                        vo.setAvatar(userInfo.getAvatarUrl());
                    }

                    // 填充奖品等级信息
                    LotteryPrize prize = prizeMap.get(record.getPrizeId());
                    if (prize != null) {
                        vo.setPrizeLevel(prize.getLevel());
                        PrizeLevel level = PrizeLevel.getByCode(prize.getLevel());
                        if (level != null) {
                            vo.setPrizeLevelDesc(level.getDescription());
                        }
                    }

                    // 状态描述
                    vo.setClaimStatusDesc(LotteryRecordStatus.getByCode(record.getStatus()) != null
                            ? LotteryRecordStatus.getByCode(record.getStatus()).getDescription() : "");

                    return vo;
                })
                .collect(Collectors.toList());
    }

    @Override
    public IPage<LotteryRecordVO> getUserRecords(Long userId, Long activityId, Integer type,
                                                 Integer status, int page, int size) {
        Page<LotteryRecord> pageParam = new Page<>(page, size);
        IPage<LotteryRecord> records = recordMapper.selectPageByUser(
                pageParam, userId, activityId, type, status);

        Page<LotteryRecordVO> result = new Page<>(records.getCurrent(), records.getSize(), records.getTotal());
        List<LotteryRecordVO> voList = records.getRecords().stream()
                .map(this::convertToRecordVO)
                .collect(Collectors.toList());
        result.setRecords(voList);
        return result;
    }

    @Override
    public IPage<PrizeVO> getPrizeList(Long merchantId, int page, int size, String name, Integer level, Integer status) {
        Page<LotteryPrize> pageParam = new Page<>(page, size);
        com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<LotteryPrize> wrapper =
                new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<LotteryPrize>()
                        .eq("merchant_id", merchantId);
        if (name != null && !name.trim().isEmpty()) {
            wrapper.like("name", name.trim());
        }
        if (level != null) {
            wrapper.eq("level", level);
        }
        if (status != null) {
            wrapper.eq("status", status);
        }
        wrapper.orderByDesc("create_time");

        IPage<LotteryPrize> prizes = prizeMapper.selectPage(pageParam, wrapper);

        Page<PrizeVO> result = new Page<>(prizes.getCurrent(), prizes.getSize(), prizes.getTotal());
        List<PrizeVO> voList = prizes.getRecords().stream()
                .map(this::convertToPrizeVO)
                .collect(Collectors.toList());
        result.setRecords(voList);
        return result;
    }

    @Override
    public PrizeVO getPrizeById(Long merchantId, Long prizeId) {
        LotteryPrize prize = prizeMapper.selectById(prizeId);
        if (prize == null || !prize.getMerchantId().equals(merchantId)) {
            throw new BusinessException(ResultCode.PRIZE_NOT_EXIST);
        }
        return convertToPrizeVO(prize);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PrizeVO createPrize(Long merchantId, PrizeDTO prizeDTO) {
        LotteryPrize prize = new LotteryPrize();
        prize.setMerchantId(merchantId);
        prize.setName(prizeDTO.getName());
        prize.setImage(prizeDTO.getImage());
        prize.setDescription(prizeDTO.getDescription());
        prize.setStock(prizeDTO.getStock());
        prize.setWinRate(prizeDTO.getWinRate());
        prize.setLevel(prizeDTO.getLevel());
        prize.setSortOrder(prizeDTO.getSortOrder() != null ? prizeDTO.getSortOrder() : 0);
        prize.setStatus(prizeDTO.getStatus() != null ? prizeDTO.getStatus() : 1);
        prizeMapper.insert(prize);
        return convertToPrizeVO(prize);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PrizeVO updatePrize(Long merchantId, PrizeDTO prizeDTO) {
        if (prizeDTO.getId() == null) {
            throw new BusinessException(ResultCode.PARAM_ERROR);
        }

        LotteryPrize prize = prizeMapper.selectById(prizeDTO.getId());
        if (prize == null || !prize.getMerchantId().equals(merchantId)) {
            throw new BusinessException(ResultCode.PRIZE_NOT_EXIST);
        }

        // 仅更新非null字段，避免部分更新时清空已有数据
        if (prizeDTO.getName() != null) {
            prize.setName(prizeDTO.getName());
        }
        if (prizeDTO.getImage() != null) {
            prize.setImage(prizeDTO.getImage());
        }
        if (prizeDTO.getDescription() != null) {
            prize.setDescription(prizeDTO.getDescription());
        }
        if (prizeDTO.getStock() != null) {
            prize.setStock(prizeDTO.getStock());
        }
        if (prizeDTO.getWinRate() != null) {
            prize.setWinRate(prizeDTO.getWinRate());
        }
        if (prizeDTO.getLevel() != null) {
            prize.setLevel(prizeDTO.getLevel());
        }
        if (prizeDTO.getSortOrder() != null) {
            prize.setSortOrder(prizeDTO.getSortOrder());
        }
        if (prizeDTO.getStatus() != null) {
            prize.setStatus(prizeDTO.getStatus());
        }
        prizeMapper.updateById(prize);

        return convertToPrizeVO(prize);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deletePrize(Long merchantId, Long prizeId) {
        LotteryPrize prize = prizeMapper.selectById(prizeId);
        if (prize == null || !prize.getMerchantId().equals(merchantId)) {
            throw new BusinessException(ResultCode.PRIZE_NOT_EXIST);
        }
        prizeMapper.deleteById(prizeId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void configActivityPrizes(Long merchantId, Long activityId, List<Long> prizeIds) {
        Activity activity = requireMerchantLotteryActivity(merchantId, activityId);
        if (Integer.valueOf(1).equals(activity.getLotteryDrawn())) {
            throw new BusinessException(ResultCode.LOTTERY_ALREADY_DRAWN);
        }

        List<Long> distinctPrizeIds = prizeIds == null
                ? Collections.emptyList()
                : new ArrayList<>(new LinkedHashSet<>(prizeIds));
        BigDecimal totalWinRate = BigDecimal.ZERO;
        for (Long prizeId : distinctPrizeIds) {
            LotteryPrize prize = prizeMapper.selectById(prizeId);
            if (prize == null || !merchantId.equals(prize.getMerchantId())) {
                throw new BusinessException(ResultCode.PRIZE_NOT_EXIST);
            }
            BigDecimal winRate = prize.getWinRate() == null ? BigDecimal.ZERO : prize.getWinRate();
            if (winRate.compareTo(BigDecimal.ZERO) < 0 || winRate.compareTo(BigDecimal.ONE) > 0) {
                throw new BusinessException(ResultCode.PARAM_ERROR, "单个奖品中奖概率必须在0%到100%之间");
            }
            totalWinRate = totalWinRate.add(winRate);
        }
        if (totalWinRate.compareTo(BigDecimal.ONE) > 0) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "活动奖品中奖概率总和不能超过100%");
        }

        activityPrizeMapper.deleteByActivityId(activityId);

        for (Long prizeId : distinctPrizeIds) {
            LotteryPrize prize = prizeMapper.selectById(prizeId);
            activityPrizeMapper.insertAssociation(activityId, prizeId,
                    prize.getStock() == null ? 0 : prize.getStock());
        }
    }

    @Override
    public List<Long> getConfiguredPrizeIds(Long merchantId, Long activityId) {
        requireMerchantLotteryActivity(merchantId, activityId);
        return activityPrizeMapper.selectPrizeIdsByActivityId(activityId);
    }

    @Override
    public LotteryEligibilityVO getEligibility(Long userId, Long activityId) {
        LotteryEligibilityVO vo = new LotteryEligibilityVO();

        // 1. 直接抽奖活动无需活动报名；赛事活动仍要求先报名
        Activity activity = activityService.getActivityDetail(activityId);
        validateLotteryActivity(activity);
        boolean requiresEnrollment = Integer.valueOf(1).equals(activity.getType());
        Enrollment enrollment = requiresEnrollment
                ? enrollmentService.getByUserAndActivity(userId, activityId) : null;
        boolean enrolled = !requiresEnrollment || (enrollment != null
                && Integer.valueOf(1).equals(enrollment.getPaymentStatus()));
        vo.setEnrolled(enrolled);

        // 2. 校验场次达标
        Integer requiredMatchCount = activity == null || activity.getRequiredMatchCount() == null
                ? 0 : activity.getRequiredMatchCount();
        vo.setRequiredMatchCount(requiredMatchCount);

        int currentMatchCount = 0;
        if (enrolled && requiredMatchCount > 0) {
            currentMatchCount = matchRecordMapper.countUserLotteryQualifyingCount(userId);
        }
        vo.setCurrentMatchCount(currentMatchCount);

        boolean matchQualified = requiredMatchCount <= 0 || currentMatchCount >= requiredMatchCount;
        vo.setEligible(enrolled && matchQualified);

        // 3. 是否已报名抽奖
        int registerCount = recordMapper.countByUserAndActivityAndType(userId, activityId, 1);
        vo.setRegistered(registerCount > 0);

        // 4. 活动是否已开奖
        boolean lotteryDrawn = activity != null && Integer.valueOf(1).equals(activity.getLotteryDrawn());
        vo.setLotteryDrawn(lotteryDrawn);

        // 5. 如果已开奖，查询中奖状态
        if (lotteryDrawn) {
            LotteryRecord winRecord = recordMapper.selectWinRecordByUser(userId, activityId);
            if (winRecord != null) {
                vo.setPrizeName(winRecord.getPrizeName());
            }
        }

        // 6. 提示信息
        if (!enrolled) {
            vo.setMessage("请先报名活动");
        } else if (!matchQualified) {
            vo.setMessage(String.format("比赛场次不足，当前%d场，需要%d场", currentMatchCount, requiredMatchCount));
        } else if (!lotteryDrawn) {
            if (registerCount > 0) {
                vo.setMessage("您已报名抽奖，等待开奖");
            } else {
                vo.setMessage(requiredMatchCount > 0
                        ? String.format("场次达标（%d/%d场），可以报名抽奖", currentMatchCount, requiredMatchCount)
                        : "可以报名抽奖");
            }
        } else {
            if (vo.getPrizeName() != null) {
                vo.setMessage("恭喜中奖：" + vo.getPrizeName());
            } else {
                vo.setMessage("很遗憾，您未中奖");
            }
        }

        return vo;
    }

    @Override
    public int countRegistrations(Long activityId) {
        return recordMapper.countEffectiveRegistrations(activityId);
    }

    @Override
    public IPage<LotteryRecordVO> getRecordList(Long merchantId, Long activityId, int page, int size) {
        Page<LotteryRecord> pageParam = new Page<>(page, size);
        IPage<LotteryRecord> records = recordMapper.selectPageByMerchant(pageParam, merchantId, activityId);

        Set<Long> userIds = records.getRecords().stream()
                .map(LotteryRecord::getUserId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        Set<Long> activityIds = records.getRecords().stream()
                .map(LotteryRecord::getActivityId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        Map<Long, String> userNames = new HashMap<>();
        for (Long uid : userIds) {
            try {
                UserInfoVO userInfo = userService.getUserInfo(uid);
                if (userInfo != null) {
                    userNames.put(uid, userInfo.getNickname());
                }
            } catch (Exception e) {
                log.warn("获取用户信息失败: userId={}", uid);
            }
        }

        Map<Long, String> activityTitles = new HashMap<>();
        for (Long actId : activityIds) {
            try {
                Activity act = activityService.getActivityDetail(actId);
                if (act != null) {
                    activityTitles.put(actId, act.getTitle());
                }
            } catch (Exception e) {
                log.warn("获取活动信息失败: activityId={}", actId);
            }
        }

        Page<LotteryRecordVO> result = new Page<>(records.getCurrent(), records.getSize(), records.getTotal());
        List<LotteryRecordVO> voList = records.getRecords().stream()
                .map(record -> {
                    LotteryRecordVO vo = convertToRecordVO(record);
                    vo.setUsername(userNames.getOrDefault(record.getUserId(), "未知用户"));
                    vo.setActivityTitle(activityTitles.getOrDefault(record.getActivityId(), "未知活动"));
                    return vo;
                })
                .collect(Collectors.toList());
        result.setRecords(voList);
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void claimPrize(Long merchantId, Long recordId, String remark) {
        LotteryRecord record = recordMapper.selectById(recordId);
        if (record == null) {
            throw new BusinessException(ResultCode.PRIZE_NOT_EXIST);
        }

        if (!LotteryRecordStatus.PENDING_CLAIM.getCode().equals(record.getStatus())) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "奖品状态异常，无法核销");
        }

        record.setStatus(LotteryRecordStatus.CLAIMED.getCode());
        record.setClaimTime(LocalDateTime.now());
        recordMapper.updateById(record);

        log.info("核销奖品成功: merchantId={}, recordId={}, remark={}", merchantId, recordId, remark);
    }

    /**
     * 在仍有库存的奖品中按配置概率权重进行分配。
     * 概率会按当前可用奖品重新归一化；未配置正权重时按剩余库存权重随机分配。
     */
    LotteryPrize selectPrize(List<LotteryPrize> prizes, Random random) {
        List<LotteryPrize> availablePrizes = prizes.stream()
                .filter(prize -> prize.getStock() != null && prize.getStock() > 0)
                .collect(Collectors.toList());
        if (availablePrizes.isEmpty()) {
            return null;
        }

        BigDecimal totalRate = availablePrizes.stream()
                .map(prize -> prize.getWinRate() == null ? BigDecimal.ZERO : prize.getWinRate())
                .filter(rate -> rate.compareTo(BigDecimal.ZERO) > 0)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        if (totalRate.compareTo(BigDecimal.ZERO) <= 0) {
            return selectPrizeByStock(availablePrizes, random);
        }

        BigDecimal ticket = BigDecimal.valueOf(random.nextDouble()).multiply(totalRate);
        BigDecimal cumulativeRate = BigDecimal.ZERO;

        for (LotteryPrize prize : availablePrizes) {
            if (prize.getWinRate() == null || prize.getWinRate().compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }
            cumulativeRate = cumulativeRate.add(prize.getWinRate());
            if (ticket.compareTo(cumulativeRate) < 0) {
                return prize;
            }
        }
        for (int index = availablePrizes.size() - 1; index >= 0; index--) {
            LotteryPrize prize = availablePrizes.get(index);
            if (prize.getWinRate() != null && prize.getWinRate().compareTo(BigDecimal.ZERO) > 0) {
                return prize;
            }
        }
        return availablePrizes.get(0);
    }

    private void validateLotteryActivity(Activity activity) {
        if (activity == null) {
            throw new BusinessException(ResultCode.ACTIVITY_NOT_EXIST);
        }
        if (!Integer.valueOf(1).equals(activity.getType())
                && !Integer.valueOf(2).equals(activity.getType())) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "抽奖活动类型无效");
        }
        if (ActivityStatus.CANCELED.getCode().equals(activity.getStatus())) {
            throw new BusinessException(ResultCode.ACTIVITY_CANCELED);
        }
    }

    private void validateLotteryWindow(Activity activity) {
        LocalDateTime now = LocalDateTime.now();
        if (activity.getEnrollStartTime() != null && now.isBefore(activity.getEnrollStartTime())) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "抽奖报名尚未开始");
        }
        if (activity.getEnrollEndTime() != null && !now.isBefore(activity.getEnrollEndTime())) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "抽奖报名已截止");
        }
    }

    private LotteryPrize selectPrizeByStock(List<LotteryPrize> prizes, Random random) {
        long totalStock = prizes.stream().mapToLong(LotteryPrize::getStock).sum();
        long ticket = random.nextLong(totalStock);
        for (LotteryPrize prize : prizes) {
            if (ticket < prize.getStock()) {
                return prize;
            }
            ticket -= prize.getStock();
        }
        return prizes.get(prizes.size() - 1);
    }

    /**
     * 校验活动存在、属于当前商家且为抽奖活动。
     */
    private Activity requireMerchantLotteryActivity(Long merchantId, Long activityId) {
        Activity activity = activityService.getActivityDetail(activityId);
        if (activity == null || !merchantId.equals(activity.getMerchantId())
                || !Integer.valueOf(2).equals(activity.getType())) {
            throw new BusinessException(ResultCode.ACTIVITY_NOT_EXIST);
        }
        return activity;
    }

    private PrizeVO convertToPrizeVO(LotteryPrize prize) {
        PrizeVO vo = new PrizeVO();
        vo.setId(prize.getId());
        vo.setName(prize.getName());
        vo.setImage(prize.getImage());
        vo.setDescription(prize.getDescription());
        vo.setStock(prize.getStock());
        vo.setWinRate(prize.getWinRate());
        vo.setLevel(prize.getLevel());
        vo.setLevelDesc(prize.getLevel() != null && PrizeLevel.getByCode(prize.getLevel()) != null
                ? PrizeLevel.getByCode(prize.getLevel()).getDescription() : "");
        vo.setSortOrder(prize.getSortOrder());
        vo.setStatus(prize.getStatus());
        vo.setHasStock(prize.getStock() != null && prize.getStock() > 0);
        return vo;
    }

    private LotteryRecordVO convertToRecordVO(LotteryRecord record) {
        LotteryRecordVO vo = new LotteryRecordVO();
        vo.setId(record.getId());
        vo.setUserId(record.getUserId());
        vo.setActivityId(record.getActivityId());
        vo.setType(record.getType());
        vo.setPrizeId(record.getPrizeId());
        vo.setPrizeName(record.getPrizeName());
        vo.setPrizeImage(record.getPrizeImage());
        vo.setIsWin(record.getStatus() != null && !record.getStatus().equals(LotteryRecordStatus.NOT_WON.getCode())
                && Integer.valueOf(2).equals(record.getType()));
        vo.setStatus(record.getStatus());
        vo.setStatusDesc(LotteryRecordStatus.getByCode(record.getStatus()) != null
                ? LotteryRecordStatus.getByCode(record.getStatus()).getDescription() : "");
        vo.setEnrollTime(record.getEnrollTime());
        vo.setWinTime(record.getWinTime());
        vo.setClaimTime(record.getClaimTime());
        return vo;
    }

    private WinnerVO convertToWinnerVO(LotteryRecord record, LotteryPrize prize) {
        WinnerVO vo = new WinnerVO();
        vo.setRecordId(record.getId());
        vo.setUserId(record.getUserId());
        vo.setPrizeId(record.getPrizeId());
        vo.setPrizeName(record.getPrizeName());
        vo.setPrizeImage(record.getPrizeImage());
        vo.setWinTime(record.getWinTime());
        vo.setClaimStatus(1);

        try {
            UserInfoVO userInfo = userService.getUserInfo(record.getUserId());
            if (userInfo != null) {
                vo.setUsername(userInfo.getNickname());
                vo.setAvatar(userInfo.getAvatarUrl());
            }
        } catch (Exception e) {
            log.warn("获取中奖用户信息失败: userId={}", record.getUserId());
        }

        if (prize != null) {
            vo.setPrizeLevel(prize.getLevel());
            PrizeLevel level = PrizeLevel.getByCode(prize.getLevel());
            if (level != null) {
                vo.setPrizeLevelDesc(level.getDescription());
            }
        }

        return vo;
    }
}
