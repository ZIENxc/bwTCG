package com.tcg.activity.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.tcg.activity.dto.PrizeDTO;
import com.tcg.activity.vo.LotteryRecordVO;
import com.tcg.activity.vo.LotteryEligibilityVO;
import com.tcg.activity.vo.PrizeVO;
import com.tcg.activity.vo.WinnerVO;

import java.util.List;

/**
 * 抽奖服务接口
 * 提供抽奖报名、统一开奖、奖品管理、记录查询等功能
 *
 * @author TCG Team
 * @version 2.0.0
 */
public interface LotteryService {

    /**
     * 查询活动的奖品列表(用于前端展示)
     *
     * @param activityId 活动ID
     * @return 奖品列表
     */
    List<PrizeVO> getPrizesByActivity(Long activityId);

    /**
     * 用户报名抽奖（场次达标后可报名）
     *
     * @param userId     用户ID
     * @param activityId 活动ID
     * @return 报名结果
     */
    LotteryEligibilityVO register(Long userId, Long activityId);

    /** 取消尚未开奖的抽选报名。 */
    LotteryEligibilityVO cancelRegistration(Long userId, Long activityId);

    /**
     * 商家统一开奖（从所有报名用户中抽取中奖者）
     *
     * @param merchantId 商家ID
     * @param activityId 活动ID
     * @return 中奖记录列表
     */
    List<WinnerVO> openLottery(Long merchantId, Long activityId);

    /**
     * 查询中奖名单
     *
     * @param activityId 活动ID
     * @return 中奖列表
     */
    List<WinnerVO> getWinners(Long activityId);

    /**
     * 查询用户的抽奖记录列表
     *
     * @param userId     用户ID
     * @param activityId 活动ID(可为空)
     * @param type       记录类型(可为空)
     * @param status     记录状态(可为空)
     * @param page       页码
     * @param size       每页数量
     * @return 抽奖记录分页
     */
    IPage<LotteryRecordVO> getUserRecords(Long userId, Long activityId, Integer type,
                                          Integer status, int page, int size);

    /**
     * 查询奖品列表(商家管理)
     *
     * @param merchantId 商家ID
     * @param page       页码
     * @param size       每页数量
     * @param name       奖品名称(模糊查询)
     * @param level      奖品等级
     * @param status     状态
     * @return 奖品分页
     */
    IPage<PrizeVO> getPrizeList(Long merchantId, int page, int size, String name, Integer level, Integer status);

    /**
     * 查询奖品详情(商家管理)
     *
     * @param merchantId 商家ID
     * @param prizeId    奖品ID
     * @return 奖品详情
     */
    PrizeVO getPrizeById(Long merchantId, Long prizeId);

    /**
     * 创建奖品(商家管理)
     *
     * @param merchantId 商家ID
     * @param prizeDTO  奖品信息
     * @return 创建的奖品
     */
    PrizeVO createPrize(Long merchantId, PrizeDTO prizeDTO);

    /**
     * 更新奖品(商家管理)
     *
     * @param merchantId 商家ID
     * @param prizeDTO  奖品信息
     * @return 更新的奖品
     */
    PrizeVO updatePrize(Long merchantId, PrizeDTO prizeDTO);

    /**
     * 删除奖品(商家管理)
     *
     * @param merchantId 商家ID
     * @param prizeId    奖品ID
     */
    void deletePrize(Long merchantId, Long prizeId);

    /**
     * 配置活动奖品(商家管理)
     *
     * @param merchantId 商家ID
     * @param activityId 活动ID
     * @param prizeIds   奖品ID列表
     */
    void configActivityPrizes(Long merchantId, Long activityId, List<Long> prizeIds);

    /**
     * 查询活动已配置的奖品ID列表
     *
     * @param merchantId 商家ID
     * @param activityId 活动ID
     * @return 奖品ID列表
     */
    List<Long> getConfiguredPrizeIds(Long merchantId, Long activityId);

    /**
     * 查询用户抽奖达标状态
     *
     * @param userId     用户ID
     * @param activityId 活动ID
     * @return 达标状态
     */
    LotteryEligibilityVO getEligibility(Long userId, Long activityId);

    /**
     * 查询报名人数
     *
     * @param activityId 活动ID
     * @return 报名人数
     */
    int countRegistrations(Long activityId);

    /**
     * 查询抽奖记录列表(商家端)
     *
     * @param merchantId 商家ID
     * @param activityId 活动ID(可为空)
     * @param page       页码
     * @param size       每页数量
     * @return 抽奖记录分页
     */
    IPage<LotteryRecordVO> getRecordList(Long merchantId, Long activityId, int page, int size);

    /**
     * 核销奖品
     *
     * @param merchantId 商家ID
     * @param recordId   抽奖记录ID
     * @param remark     核销备注
     */
    void claimPrize(Long merchantId, Long recordId, String remark);
}
