package com.mall.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.mall.common.result.PageResult;
import com.mall.model.entity.SensitiveWord;

import java.util.List;

public interface SensitiveWordService extends IService<SensitiveWord> {

    PageResult<SensitiveWord> getPage(int page, int pageSize);

    void addWord(SensitiveWord word);

    void updateWord(SensitiveWord word);

    void deleteWord(Long id);

    boolean containsSensitive(String text);
}
