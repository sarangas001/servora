package com.saranga.Utils;

import com.saranga.exception.ApiException;
import com.saranga.repo.IBusinessRepo;
import org.springframework.stereotype.Component;

@Component
public class BusinessUtils {

    private final IBusinessRepo repo;

    public BusinessUtils(IBusinessRepo repo) {
        this.repo = repo;
    }

    public void findOwner(Integer id)
    {
        Integer userId = repo.fetchBusinessOwner(id).orElseThrow(() -> ApiException.notFound("Business not found"));
        if (userId == null || !userId.equals(UserUtils.getUser().getId()))
        {
            throw ApiException.notFound("Business not found");
        }
    }
}
