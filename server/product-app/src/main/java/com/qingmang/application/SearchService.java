package com.qingmang.application;

import com.qingmang.common.api.ApiResponse;
import com.qingmang.common.api.PageResult;
import com.qingmang.common.constant.BizConstants;
import com.qingmang.infrastructure.mapper.SearchQueryMapper;
import com.qingmang.interfaces.dto.SearchQuery;
import com.qingmang.interfaces.dto.UserSearchQuery;
import com.qingmang.interfaces.vo.KeywordVO;
import com.qingmang.interfaces.vo.UserSearchItemVO;
import com.qingmang.interfaces.vo.VideoListItemVO;
import com.qingmang.interfaces.vo.PostVO;
import com.qingmang.infrastructure.mapper.SocialQueryMapper;
import com.qingmang.support.AuthContext;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 搜索。
 *
 * <p>明细查 MySQL 全文索引，热榜走 Redis 缓存；关键词计数交给独立的
 * {@link SearchRecorder}，确保事务注解通过 Spring 代理生效。</p>
 */
@Service
public class SearchService {

    private final SearchQueryMapper queryMapper;
    private final SocialQueryMapper socialQueryMapper;
    private final SearchRecorder recorder;

    public SearchService(SearchQueryMapper queryMapper, SocialQueryMapper socialQueryMapper, SearchRecorder recorder) {
        this.queryMapper = queryMapper;
        this.socialQueryMapper = socialQueryMapper;
        this.recorder = recorder;
    }

    public ApiResponse<PageResult<VideoListItemVO>> search(SearchQuery q) {
        String keyword = q.getKeyword() == null ? "" : q.getKeyword().trim();
        if (keyword.isEmpty()) {
            // 空关键词就是浏览全部，不进全文检索
            return ApiResponse.ok(PageResult.empty(q.getPageNum(), q.getPageSize()));
        }
        recorder.record(keyword);

        int size = Math.min(Math.max(q.getPageSize() == null ? BizConstants.DEFAULT_PAGE_SIZE : q.getPageSize(), 1),
                BizConstants.MAX_PAGE_SIZE);
        List<VideoListItemVO> rows = queryMapper.searchVideos(
                keyword, keyword.codePointCount(0, keyword.length()) == 1,
                q.getCategoryId(), q.getCursorId(), q.getSort(), size + 1);
        boolean hasMore = rows.size() > size;
        if (hasMore) {
            rows = rows.subList(0, size);
        }
        return ApiResponse.ok(PageResult.of(rows, hasMore ? -1 : rows.size(), q.getPageNum(), size));
    }

    @Cacheable(cacheNames = "hotKeyword",
            key = "'top:' + T(java.lang.Math).min(T(java.lang.Math).max(#limit, 1), 50)")
    public List<KeywordVO> hot(int limit) {
        return queryMapper.hotKeywords(Math.min(Math.max(limit, 1), 50));
    }

    /**
     * 用户搜索。搜索页的「用户」结果页签。
     *
     * <p>offset 分页是为了让前端原有的页码条继续能用；用户搜索不接热榜，
     * 也不记关键词计数，所以没走 recorder。</p>
     */
    public ApiResponse<PageResult<UserSearchItemVO>> searchUsers(UserSearchQuery q) {
        String keyword = q.getKeyword() == null ? "" : q.getKeyword().trim();
        if (keyword.isEmpty()) {
            return ApiResponse.ok(PageResult.empty(q.getPageNum(), q.getPageSize()));
        }
        int size = Math.min(Math.max(q.getPageSize() == null ? BizConstants.DEFAULT_PAGE_SIZE : q.getPageSize(), 1),
                BizConstants.MAX_PAGE_SIZE);
        long pageNum = Math.max(q.getPageNum() == null ? 1L : q.getPageNum(), 1L);
        long offset = (pageNum - 1) * size;

        List<UserSearchItemVO> rows = queryMapper.searchUsers(
                keyword, AuthContext.currentUserIdOrNull(), q.getSort(), (int) offset, size + 1);
        boolean hasMore = rows.size() > size;
        if (hasMore) {
            rows = rows.subList(0, size);
        }
        // 有下一页时同样不查总数，-1 表示「总数未知」
        return ApiResponse.ok(PageResult.of(rows, hasMore ? -1 : offset + rows.size(), pageNum, size));
    }

    public ApiResponse<PageResult<PostVO>> searchPosts(SearchQuery q) {
        String keyword = q.getKeyword() == null ? "" : q.getKeyword().trim();
        if (keyword.isEmpty()) {
            return ApiResponse.ok(PageResult.empty(q.getPageNum(), q.getPageSize()));
        }
        int size = Math.min(Math.max(q.getPageSize() == null ? BizConstants.DEFAULT_PAGE_SIZE : q.getPageSize(), 1),
                BizConstants.MAX_PAGE_SIZE);
        long pageNum = Math.max(q.getPageNum() == null ? 1L : q.getPageNum(), 1L);
        long offset = (pageNum - 1) * size;
        List<PostVO> rows = socialQueryMapper.searchPosts(
                AuthContext.currentUserIdOrNull(), keyword, q.getSort(),
                Boolean.TRUE.equals(q.getFollowingOnly()), q.getType() == null ? 1 : q.getType(),
                (int) offset, size + 1);
        boolean hasMore = rows.size() > size;
        if (hasMore) {
            rows = rows.subList(0, size);
        }
        return ApiResponse.ok(PageResult.of(rows, hasMore ? -1 : offset + rows.size(), pageNum, size));
    }
}