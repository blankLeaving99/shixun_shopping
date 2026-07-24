package com.mall.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mall.common.result.PageResult;
import com.mall.dao.mapper.SensitiveWordMapper;
import com.mall.model.entity.SensitiveWord;
import com.mall.service.SensitiveWordService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Locale;

@Service
public class SensitiveWordServiceImpl extends ServiceImpl<SensitiveWordMapper, SensitiveWord> implements SensitiveWordService {

    @Override
    public PageResult<SensitiveWord> getPage(int page, int pageSize) {
        Page<SensitiveWord> pageParam = new Page<>(page, pageSize);
        Page<SensitiveWord> result = this.page(pageParam, new LambdaQueryWrapper<SensitiveWord>()
                .orderByDesc(SensitiveWord::getCreateTime));
        return PageResult.of(result.getRecords(), result.getTotal(), page, pageSize);
    }

    @Override
    public void addWord(SensitiveWord word) {
        this.save(word);
    }

    @Override
    public void updateWord(SensitiveWord word) {
        this.updateById(word);
    }

    @Override
    public void deleteWord(Long id) {
        this.removeById(id);
    }

    @Override
    public boolean containsSensitive(String text) {
        if (text == null || text.isEmpty()) {
            return false;
        }
        List<SensitiveWord> words = this.list(new LambdaQueryWrapper<SensitiveWord>()
                .eq(SensitiveWord::getStatus, 1));
        String lowerText = text.toLowerCase(Locale.ROOT);
        for (SensitiveWord word : words) {
            if (word.getWord() != null && lowerText.contains(word.getWord().toLowerCase(Locale.ROOT))) {
                return true;
            }
        }
        return false;
    }
}
