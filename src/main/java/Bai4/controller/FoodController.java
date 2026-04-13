package Bai4.controller;

import Bai4.model.Food;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.File;
import java.io.IOException;
import java.util.*;

@Controller
@RequestMapping("/food")
public class FoodController {

    private static final List<Food> foodList = new ArrayList<>();
    private static int currentId = 1;
    @GetMapping("/add")
    public String showForm(Model model) {
        model.addAttribute("food", new Food());
        model.addAttribute("categories", List.of("Khai vị", "Món chính", "Đồ uống", "Tráng miệng"));
        return "food-add";
    }
    @PostMapping("/add")
    public String addFood(
            @ModelAttribute Food food,
            @RequestParam("image") MultipartFile file,
            RedirectAttributes redirectAttributes,
            Model model
    ) {
        if (file.isEmpty()) {
            model.addAttribute("error", "Vui lòng chọn ảnh!");
            return "food-add";
        }
        String originalName = file.getOriginalFilename();
        if (originalName == null ||
                !(originalName.endsWith(".jpg") ||
                        originalName.endsWith(".jpeg") ||
                        originalName.endsWith(".png"))) {

            model.addAttribute("error", "Chỉ nhận ảnh (.jpg, .png, .jpeg)");
            return "food-add";
        }
        if (food.getPrice() < 0) {
            model.addAttribute("error", "Giá phải >= 0");
            return "food-add";
        }
        String uniqueName = System.currentTimeMillis() + "_" + originalName;

        String uploadDir = "C:/RikkeiFood_Temp/";
        File dir = new File(uploadDir);
        if (!dir.exists()) dir.mkdirs();

        String filePath = uploadDir + uniqueName;

        try {
            file.transferTo(new File(filePath));
        } catch (IOException e) {
            model.addAttribute("error", "Lỗi upload file!");
            return "food-add";
        }
        food.setId(currentId++);
        food.setImagePath(filePath);
        foodList.add(food);
        System.out.println("=== THÊM MÓN ===");
        System.out.println("ID: " + food.getId());
        System.out.println("Tên: " + food.getName());
        System.out.println("Tổng món: " + foodList.size());
        redirectAttributes.addFlashAttribute("success", "Thêm món thành công!");

        return "redirect:/food/detail?id=" + food.getId();
    }
    @GetMapping("/detail")
    public String showDetail(@RequestParam("id") int id, Model model) {

        Food found = null;
        for (Food f : foodList) {
            if (f.getId() == id) {
                found = f;
                break;
            }
        }

        model.addAttribute("food", found);
        return "food-detail";
    }
}