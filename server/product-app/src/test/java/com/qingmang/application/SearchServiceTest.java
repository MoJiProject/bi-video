package com.qingmang.application;

import com.qingmang.infrastructure.mapper.SearchQueryMapper;
import com.qingmang.infrastructure.mapper.SocialQueryMapper;
import com.qingmang.interfaces.dto.SearchQuery;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SearchServiceTest {

    @Mock
    private SearchQueryMapper queryMapper;

    @Mock
    private SocialQueryMapper socialQueryMapper;

    @Mock
    private SearchRecorder recorder;

    @Test
    void singleCharacterVideoSearchUsesSubstringMatching() {
        when(queryMapper.searchVideos("给", true, null, null, "hot", 21)).thenReturn(List.of());
        SearchQuery query = new SearchQuery();
        query.setKeyword("给");

        new SearchService(queryMapper, socialQueryMapper, recorder).search(query);

        verify(queryMapper).searchVideos("给", true, null, null, "hot", 21);
    }

    @Test
    void multiCharacterVideoSearchKeepsFullTextMatching() {
        when(queryMapper.searchVideos("寒蝉", false, null, null, "hot", 21)).thenReturn(List.of());
        SearchQuery query = new SearchQuery();
        query.setKeyword("寒蝉");

        new SearchService(queryMapper, socialQueryMapper, recorder).search(query);

        verify(queryMapper).searchVideos("寒蝉", false, null, null, "hot", 21);
    }
}
