package com.snowCool.serviceImpl;

import com.snowCool.dto.ChallanDTO;
import com.snowCool.dto.ChallanItemDTO;
import com.snowCool.model.Challan;
import com.snowCool.model.ChallanItem;
import com.snowCool.model.Customer;
import com.snowCool.model.ChallanType;
import com.snowCool.model.CustomerInventory;
import com.snowCool.repositories.ChallanRepository;
import com.snowCool.repositories.CustomerRepository;
import com.snowCool.repositories.ApplicationSettingsRepository;
import com.snowCool.repositories.CustomerInventoryRepository;
import com.snowCool.model.ApplicationSettings;
import com.snowCool.service.ChallanService;
import com.snowCool.exception.CustomException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
@Transactional
public class ChallanServiceImpl implements ChallanService {
    @Autowired
    private ChallanRepository challanRepository;
    @Autowired
    private CustomerRepository customerRepository;
    @Autowired
    private ApplicationSettingsRepository appSettingsRepository;
    @Autowired
    private CustomerInventoryRepository customerInventoryRepository;

    private Challan dtoToEntity(ChallanDTO dto) {
        Challan c = new Challan();
        Customer customer = customerRepository.findById(dto.getCustomerId())
            .orElseThrow(() -> new CustomException("Customer not found with id: " + dto.getCustomerId()));
        c.setCustomer(customer);
        c.setSiteLocation(dto.getSiteLocation());
        c.setVehicleNumber(dto.getVehicleNumber());
        c.setDriverName(dto.getDriverName());
        c.setTransporter(dto.getTransporter());
        c.setCustomerPhoneNo(dto.getContactNumber());
        c.setDriverNumber(dto.getDriverNumber());
        c.setDate(dto.getDate()); // map challan type: DTO now carries ChallanType enum
        if (dto.getChallanType() != null) {
            c.setChallanType(dto.getChallanType());
        } else {
            c.setChallanType(ChallanType.RECEIVE);
        }
        return c;
    }

    private ChallanDTO entityToDto(Challan c) {
        ChallanDTO dto = new ChallanDTO();
        dto.setId(c.getId());
        dto.setCustomerId(c.getCustomer().getId());
        dto.setCustomerName(c.getCustomer().getName());
        dto.setContactNumber(c.getCustomer().getContactNumber());
        dto.setSiteLocation(c.getSiteLocation());
        dto.setVehicleNumber(c.getVehicleNumber());
        dto.setDriverName(c.getDriverName());
        dto.setTransporter(c.getTransporter());
        dto.setChallanNumber(c.getChallanNumber());
        // map challan type enum to DTO enum (null -> RECEIVE)
        if (c.getChallanType() != null) {
            dto.setChallanType(c.getChallanType());
        } else {
            dto.setChallanType(ChallanType.RECEIVE);
        }
        return dto;
    }

    private List<ChallanItem> dtoItemsToEntities(List<ChallanItemDTO> dtos, Challan challan) {
        if (dtos == null) return null;
        return dtos.stream().map(dto -> {
            ChallanItem item = new ChallanItem();
            item.setChallan(challan);
            item.setName(dto.getName());
            item.setQty(dto.getQty());
            item.setSrNo(dto.getSrNo());
            // propagate new batch fields
            item.setGoodsItemId(dto.getGoodsItemId());
            // prefer explicit batchRef; fall back to srNo if batchRef missing
            item.setBatchRef(dto.getBatchRef() != null && !dto.getBatchRef().isBlank() ? dto.getBatchRef() : dto.getSrNo());
            return item;
        }).collect(Collectors.toList());
    }

    private List<ChallanItemDTO> entityItemsToDtos(List<ChallanItem> items) {
        if (items == null) return null;
        return items.stream().map(item -> {
            ChallanItemDTO dto = new ChallanItemDTO();
            dto.setName(item.getName());
            dto.setQty(item.getQty());
            dto.setSrNo(item.getSrNo());
            dto.setGoodsItemId(item.getGoodsItemId());
            dto.setBatchRef(item.getBatchRef());
            return dto;
        }).collect(Collectors.toList());
    }

    private String formatChallanNumber(ApplicationSettings s) {
        // Handle reset policy
        java.time.LocalDate now = java.time.LocalDate.now();
        String policy = s.getChallanSequenceResetPolicy();
        java.time.LocalDate last = s.getSequenceLastResetDate();
        boolean reset = false;
        if (policy != null) {
            switch (policy.toUpperCase()) {
                case "YEAR":
                    reset = (last == null) || (last.getYear() != now.getYear());
                    break;
                case "MONTH":
                    reset = (last == null) || (last.getYear() != now.getYear() || last.getMonthValue() != now.getMonthValue());
                    break;
                case "DAY":
                    reset = (last == null) || (!last.equals(now));
                    break;
                default:
                    reset = false; // NONE or unknown
            }
        }
        if (reset) {
            s.setChallanSequence(1);
            s.setSequenceLastResetDate(now);
        }

        int next = (s.getChallanSequence() == null || s.getChallanSequence() < 1) ? 1 : s.getChallanSequence();
        String year = String.valueOf(now.getYear());
        String yy = year.substring(2);
        String mm = String.format("%02d", now.getMonthValue());
        String dd = String.format("%02d", now.getDayOfMonth());
        String format = s.getChallanNumberFormat();
        if (format == null || format.isEmpty()) {
            String prefix = s.getInvoicePrefix() != null ? s.getInvoicePrefix() : "CH-";
            format = prefix + "{YYYY}-{SEQ:5}";
        }
        // Replace date tokens
        String result = format
                .replace("{YYYY}", year)
                .replace("{YY}", yy)
                .replace("{MM}", mm)
                .replace("{DD}", dd);
        // Replace {SEQ:n}
        Pattern p = Pattern.compile("\\{SEQ:(\\d+)\\}");
        Matcher m = p.matcher(result);
        StringBuffer sb = new StringBuffer();
        boolean found = false;
        while (m.find()) {
            found = true;
            int width = Integer.parseInt(m.group(1));
            String padded = String.format("%0" + width + "d", next);
            m.appendReplacement(sb, Matcher.quoteReplacement(padded));
        }
        m.appendTail(sb);
        result = sb.toString();
        // Replace plain {SEQ} if present
        if (result.contains("{SEQ}")) {
            result = result.replace("{SEQ}", String.valueOf(next));
        }
        // increment sequence back into settings
        s.setChallanSequence(next + 1);
        s.setSequenceLastResetDate(now);
        return result;
    }

    // New helper: apply or revert inventory effects of a challan
    private void applyInventoryEffects(Challan challan, boolean apply) {
        if (challan == null || challan.getItems() == null) return;
        Integer customerId = challan.getCustomer() != null ? challan.getCustomer().getId() : null;
        for (ChallanItem it : challan.getItems()) {
            Integer goodsId = it.getGoodsItemId();
            String batch = it.getBatchRef();
            int qty = it.getQty();
            int signedQty = 0;
            if (challan.getChallanType() == ChallanType.DELIVER) {
                signedQty = apply ? qty : -qty;
            } else { // RECEIVE or null
                signedQty = apply ? -qty : qty;
            }
            Optional<CustomerInventory> opt = customerInventoryRepository.findByCustomerIdAndGoodsItemIdAndBatchRef(customerId, goodsId, batch);
            if (opt.isPresent()) {
                CustomerInventory ci = opt.get();
                int newQty = ci.getQtyOnLoan() + signedQty;
                ci.setQtyOnLoan(Math.max(newQty, 0));
                ci.setLastUpdated(LocalDateTime.now());
                customerInventoryRepository.save(ci);
            } else {
                if (signedQty > 0) {
                    CustomerInventory ci = new CustomerInventory();
                    ci.setCustomerId(customerId);
                    ci.setGoodsItemId(goodsId);
                    ci.setBatchRef(batch);
                    ci.setQtyOnLoan(signedQty);
                    ci.setLastUpdated(LocalDateTime.now());
                    customerInventoryRepository.save(ci);
                } else {
                    // create a zero-record for traceability
                    CustomerInventory ci = new CustomerInventory();
                    ci.setCustomerId(customerId);
                    ci.setGoodsItemId(goodsId);
                    ci.setBatchRef(batch);
                    ci.setQtyOnLoan(0);
                    ci.setLastUpdated(LocalDateTime.now());
                    customerInventoryRepository.save(ci);
                }
            }
        }
    }

    @Override
    public ChallanDTO createChallan(ChallanDTO challanDTO) {
        Challan challan = dtoToEntity(challanDTO);
        // Generate challan number from settings
        ApplicationSettings s = appSettingsRepository.findTopByOrderByIdAsc().orElse(null);
        if (s == null) {
            s = new ApplicationSettings();
            s.setInvoicePrefix("CH-");
            s.setChallanSequence(1);
            s = appSettingsRepository.save(s);
        }
        String challanNo = formatChallanNumber(s);
        challan.setChallanNumber(challanNo);
        // Persist updated sequence
        appSettingsRepository.save(s);
        List<ChallanItem> items = dtoItemsToEntities(challanDTO.getItems(), challan);
        challan.setItems(items);
        Challan saved = challanRepository.save(challan);

        // Update customer inventory based on challan type
        Integer customerId = saved.getCustomer().getId();
        if (saved.getChallanType() == ChallanType.DELIVER) {
            // increment inventory
            for (ChallanItem it : saved.getItems()) {
                Integer goodsId = it.getGoodsItemId();
                String batch = it.getBatchRef();
                int qty = it.getQty();
                // upsert
                Optional<CustomerInventory> opt = customerInventoryRepository.findByCustomerIdAndGoodsItemIdAndBatchRef(customerId, goodsId, batch);
                CustomerInventory ci;
                if (opt.isPresent()) {
                    ci = opt.get();
                    ci.setQtyOnLoan(ci.getQtyOnLoan() + qty);
                    ci.setLastUpdated(LocalDateTime.now());
                } else {
                    ci = new CustomerInventory();
                    ci.setCustomerId(customerId);
                    ci.setGoodsItemId(goodsId);
                    ci.setBatchRef(batch);
                    ci.setQtyOnLoan(qty);
                    ci.setLastUpdated(LocalDateTime.now());
                }
                customerInventoryRepository.save(ci);
            }
        } else { // RECEIVE - decrement
            for (ChallanItem it : saved.getItems()) {
                Integer goodsId = it.getGoodsItemId();
                String batch = it.getBatchRef();
                int qty = it.getQty();
                Optional<CustomerInventory> opt = customerInventoryRepository.findByCustomerIdAndGoodsItemIdAndBatchRef(customerId, goodsId, batch);
                if (opt.isPresent()) {
                    CustomerInventory ci = opt.get();
                    int newQty = ci.getQtyOnLoan() - qty;
                    ci.setQtyOnLoan(Math.max(newQty, 0));
                    ci.setLastUpdated(LocalDateTime.now());
                    customerInventoryRepository.save(ci);
                } else {
                    // No existing inventory - create with zero or ignore; create with zero and log
                    CustomerInventory ci = new CustomerInventory();
                    ci.setCustomerId(customerId);
                    ci.setGoodsItemId(goodsId);
                    ci.setBatchRef(batch);
                    ci.setQtyOnLoan(0);
                    ci.setLastUpdated(LocalDateTime.now());
                    customerInventoryRepository.save(ci);
                }
            }
        }

        ChallanDTO dto = entityToDto(saved);
        dto.setChallanNumber(saved.getChallanNumber());
        dto.setItems(entityItemsToDtos(saved.getItems()));
        return dto;
    }

    @Override
    public ChallanDTO getChallanById(int id) {
        Challan challan = challanRepository.findByIdWithItems(id);
        if (challan == null) {
            throw new CustomException("Challan not found with id: " + id);
        }
        ChallanDTO dto = entityToDto(challan);
        dto.setItems(entityItemsToDtos(challan.getItems()));
        return dto;
    }

    @Override
    public List<ChallanDTO> getAllChallans() {
        return challanRepository.findAllWithItems().stream()
            .map(challan -> {
                ChallanDTO dto = entityToDto(challan);
                dto.setItems(entityItemsToDtos(challan.getItems()));
                return dto;
            })
            .collect(Collectors.toList());
    }

    @Override
    public ChallanDTO updateChallan(int id, ChallanDTO challanDTO) {
        Challan existing = challanRepository.findByIdWithItems(id);
        if (existing == null) {
            throw new CustomException("Challan not found with id: " + id);
        }

        // Revert inventory effects of existing challan before making changes
        applyInventoryEffects(existing, false);

        Customer customer = customerRepository.findById(challanDTO.getCustomerId())
            .orElseThrow(() -> new CustomException("Customer not found with id: " + challanDTO.getCustomerId()));
        existing.setCustomer(customer);
        existing.setSiteLocation(challanDTO.getSiteLocation());
        existing.setVehicleNumber(challanDTO.getVehicleNumber());
        existing.setDriverName(challanDTO.getDriverName());
        existing.setTransporter(challanDTO.getTransporter());
        // set challan type from DTO enum
        if (challanDTO.getChallanType() != null) {
            existing.setChallanType(challanDTO.getChallanType());
        } else {
            existing.setChallanType(ChallanType.RECEIVE);
        }
        // Remove old items and add new ones
        if (existing.getItems() != null) {
            existing.getItems().clear();
        }
        List<ChallanItem> items = dtoItemsToEntities(challanDTO.getItems(), existing);
        if (items != null) {
            existing.getItems().addAll(items);
        }
        Challan updated = challanRepository.save(existing);

        // Apply inventory effects for updated challan
        applyInventoryEffects(updated, true);

        ChallanDTO dto = entityToDto(updated);
        dto.setItems(entityItemsToDtos(updated.getItems()));
        return dto;
    }

    @Override
    public void deleteChallan(int id) {
        Challan existing = challanRepository.findById(id)
            .orElseThrow(() -> new CustomException("Challan not found with id: " + id));
        challanRepository.delete(existing);
    }
}
