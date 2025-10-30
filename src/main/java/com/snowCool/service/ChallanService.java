package com.snowCool.service;

import com.snowCool.dto.ChallanDTO;
import java.util.List;

public interface ChallanService {
    ChallanDTO createChallan(ChallanDTO challanDTO);
    ChallanDTO getChallanById(int id);
    List<ChallanDTO> getAllChallans();
    ChallanDTO updateChallan(int id, ChallanDTO challanDTO);
    void deleteChallan(int id);
}
