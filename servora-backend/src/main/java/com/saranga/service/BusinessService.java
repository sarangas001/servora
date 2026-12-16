package com.saranga.service;

import com.saranga.Utils.UserUtils;
import com.saranga.dto.usersDto.BusinessDto;
import com.saranga.entity.Business;
import com.saranga.entity.User;
import com.saranga.mapper.BusinessMapper;
import com.saranga.repo.IBusinessRepo;
import org.springframework.stereotype.Service;

@Service
public class BusinessService implements IBusinessService{
    private final IBusinessRepo repo;
    private final BusinessMapper mapper;

    public BusinessService(IBusinessRepo repo, BusinessMapper mapper) {
        this.repo = repo;
        this.mapper = mapper;
    }

    @Override
    public String addBusiness(BusinessDto businessDto) {

        User user = UserUtils.getUser();

        Business business = mapper.toBusiness(businessDto);

        business.setUser(user);
        repo.save(business);
        return "Succsfully Added the business";
    }
}
