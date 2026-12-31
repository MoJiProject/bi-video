package com.qingmang.application;

import com.qingmang.infrastructure.mapper.SearchStatMapper;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 搜索词计数。
 *
 * <p>热搜榜通过短 TTL 刷新，避免每次搜索都清空缓存并造成热点回源。</p>
 */
@Service
public class SearchRecorder {

    private final SearchStatMapper statMapper;

    public SearchRecorder(SearchStatMapper statMapper) {
        this.statMapper = statMapper;
    }

    @Transactional
    public void record(String rawKeyword) {
        String keyword = rawKeyword.length() > 64 ? rawKeyword.substring(0, 64) : rawKeyword;
        LocalDateTime now = LocalDateTime.now();

        if (statMapper.bumpTotal(keyword, now) == 0) {
            try {
                statMapper.insertTotal(keyword, now);
            } catch (DuplicateKeyException ignored) {
                statMapper.bumpTotal(keyword, now);
            }
        }

        LocalDate today = LocalDate.now();
        if (statMapper.bumpDaily(today, keyword) == 0) {
            try {
                statMapper.insertDaily(today, keyword);
            } catch (DuplicateKeyException ignored) {
                statMapper.bumpDaily(today, keyword);
            }
        }
    }
}