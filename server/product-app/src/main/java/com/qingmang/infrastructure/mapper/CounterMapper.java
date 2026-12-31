package com.qingmang.infrastructure.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 计数列的原子自增。
 *
 * <p>老代码是「先 select 出计数 → Java 里 +1 → update 回去」，
 * 并发下会互相覆盖。这里一律用数据库自增，少一次往返也没有竞态。</p>
 */
@Mapper
public interface CounterMapper {

    /** 校验视频及作者仍有效，并在单条语句中原子增加播放量。 */
    int increaseVideoPlayCount(@Param("videoId") Long videoId);

    /** 对已有的 video_stats 行原子增加指定计数。 */
    int increaseVideoStat(@Param("videoId") Long videoId, @Param("column") String column,
                          @Param("delta") int delta);

    /** video_stats 某列 -1，下限为 0。 */
    int decreaseVideoStat(@Param("videoId") Long videoId, @Param("column") String column,
                          @Param("delta") int delta);

    /** user_stats 某列 +delta。 */
    int increaseUserStat(@Param("userId") Long userId, @Param("column") String column,
                         @Param("delta") int delta);
}