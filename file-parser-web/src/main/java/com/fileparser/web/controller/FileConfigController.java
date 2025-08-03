package com.fileparser.web.controller;

import com.fileparser.common.entity.FileConfig;
import com.fileparser.common.util.Result;
import com.fileparser.core.service.FileConfigService;
import com.fileparser.web.dto.FileConfigDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;
import java.util.List;

/**
 * 文件配置控制器
 * 提供文件配置的增删改查功能
 */
@Controller
@RequestMapping("/config")
public class FileConfigController {
    
    private static final Logger logger = LoggerFactory.getLogger(FileConfigController.class);
    
    @Autowired
    private FileConfigService fileConfigService;
    
    /**
     * 显示配置列表页面
     */
    @GetMapping
    public String index(Model model) {
        try {
            Result<List<FileConfig>> result = fileConfigService.findAll();
            if (result.getCode() == 200) {
                model.addAttribute("configs", result.getData());
            } else {
                model.addAttribute("configs", List.of());
                model.addAttribute("error", result.getMessage());
            }
            
            // 获取可用的特殊处理器
            Result<List<String>> processorsResult = fileConfigService.getAvailableSpecialProcessors();
            if (processorsResult.getCode() == 200) {
                model.addAttribute("specialProcessors", processorsResult.getData());
            } else {
                model.addAttribute("specialProcessors", List.of());
            }
            
        } catch (Exception e) {
            logger.error("获取配置列表失败", e);
            model.addAttribute("configs", List.of());
            model.addAttribute("error", "获取配置列表失败: " + e.getMessage());
        }
        
        return "config/index";
    }
    
    /**
     * 显示新增配置页面
     */
    @GetMapping("/add")
    public String showAddForm(Model model) {
        model.addAttribute("config", new FileConfigDTO());
        
        // 获取可用的特殊处理器
        Result<List<String>> processorsResult = fileConfigService.getAvailableSpecialProcessors();
        if (processorsResult.getCode() == 200) {
            model.addAttribute("specialProcessors", processorsResult.getData());
        } else {
            model.addAttribute("specialProcessors", List.of());
        }
        
        return "config/form";
    }
    
    /**
     * 显示编辑配置页面
     */
    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            Result<FileConfig> result = fileConfigService.findById(id);
            if (result.getCode() == 200 && result.getData() != null) {
                FileConfig config = result.getData();
                FileConfigDTO dto = new FileConfigDTO();
                dto.setId(config.getId());
                dto.setFilePath(config.getFilePath());
                dto.setRuleType(config.getRuleType().name());
                dto.setRuleContent(config.getRuleContent());
                dto.setEnabled(config.getEnabled());
                dto.setRemark(config.getRemark());
                
                model.addAttribute("config", dto);
                
                // 获取可用的特殊处理器
                Result<List<String>> processorsResult = fileConfigService.getAvailableSpecialProcessors();
                if (processorsResult.getCode() == 200) {
                    model.addAttribute("specialProcessors", processorsResult.getData());
                } else {
                    model.addAttribute("specialProcessors", List.of());
                }
                
                return "config/form";
            } else {
                redirectAttributes.addFlashAttribute("error", "配置不存在");
                return "redirect:/config";
            }
        } catch (Exception e) {
            logger.error("获取配置详情失败", e);
            redirectAttributes.addFlashAttribute("error", "获取配置详情失败: " + e.getMessage());
            return "redirect:/config";
        }
    }
    
    /**
     * 保存配置（新增或更新）
     */
    @PostMapping("/save")
    public String saveConfig(@Valid @ModelAttribute("config") FileConfigDTO configDTO,
                           BindingResult bindingResult,
                           Model model,
                           RedirectAttributes redirectAttributes) {
        
        if (bindingResult.hasErrors()) {
            // 获取可用的特殊处理器
            Result<List<String>> processorsResult = fileConfigService.getAvailableSpecialProcessors();
            if (processorsResult.getCode() == 200) {
                model.addAttribute("specialProcessors", processorsResult.getData());
            } else {
                model.addAttribute("specialProcessors", List.of());
            }
            return "config/form";
        }
        
        try {
            Result<FileConfig> result;
            
            if (configDTO.getId() != null) {
                // 更新
                result = fileConfigService.update(configDTO.toEntity());
            } else {
                // 新增
                result = fileConfigService.create(configDTO.toEntity());
            }
            
            if (result.getCode() == 200) {
                redirectAttributes.addFlashAttribute("success", 
                    configDTO.getId() != null ? "配置更新成功" : "配置创建成功");
            } else {
                redirectAttributes.addFlashAttribute("error", result.getMessage());
            }
            
        } catch (Exception e) {
            logger.error("保存配置失败", e);
            redirectAttributes.addFlashAttribute("error", "保存配置失败: " + e.getMessage());
        }
        
        return "redirect:/config";
    }
    
    /**
     * 删除配置
     */
    @PostMapping("/delete/{id}")
    public String deleteConfig(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            Result<Void> result = fileConfigService.delete(id);
            if (result.getCode() == 200) {
                redirectAttributes.addFlashAttribute("success", "配置删除成功");
            } else {
                redirectAttributes.addFlashAttribute("error", result.getMessage());
            }
        } catch (Exception e) {
            logger.error("删除配置失败", e);
            redirectAttributes.addFlashAttribute("error", "删除配置失败: " + e.getMessage());
        }
        
        return "redirect:/config";
    }
    
    /**
     * 启用/禁用配置
     */
    @PostMapping("/toggle/{id}")
    public String toggleConfig(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            Result<FileConfig> getResult = fileConfigService.findById(id);
            if (getResult.getCode() == 200 && getResult.getData() != null) {
                FileConfig config = getResult.getData();
                boolean newStatus = !config.getEnabled();
                
                Result<Void> result = fileConfigService.updateEnabled(id, newStatus);
                if (result.getCode() == 200) {
                    redirectAttributes.addFlashAttribute("success", 
                        newStatus ? "配置已启用" : "配置已禁用");
                } else {
                    redirectAttributes.addFlashAttribute("error", result.getMessage());
                }
            } else {
                redirectAttributes.addFlashAttribute("error", "配置不存在");
            }
        } catch (Exception e) {
            logger.error("切换配置状态失败", e);
            redirectAttributes.addFlashAttribute("error", "切换配置状态失败: " + e.getMessage());
        }
        
        return "redirect:/config";
    }
    
    /**
     * AJAX接口：获取可用的特殊处理器
     */
    @GetMapping("/processors")
    @ResponseBody
    public Result<List<String>> getSpecialProcessors() {
        return fileConfigService.getAvailableSpecialProcessors();
    }
    
    /**
     * AJAX接口：验证配置
     */
    @PostMapping("/validate")
    @ResponseBody
    public Result<String> validateConfig(@RequestBody FileConfigDTO configDTO) {
        try {
            return fileConfigService.validateConfig(configDTO.toEntity());
        } catch (Exception e) {
            logger.error("验证配置失败", e);
            return Result.error("验证配置失败: " + e.getMessage());
        }
    }
}