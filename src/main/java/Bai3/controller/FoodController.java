package Bai3.controller;

import Bai3.model.Food;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/food")
public class FoodController {
    private static final List<Food> foodList = new ArrayList<>();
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
            Model model
    ) {
        if (file.isEmpty()) {
            model.addAttribute("error", "Vui lòng chọn ảnh!");
            return "food-add";
        }
        String fileName = file.getOriginalFilename();
        if (fileName == null ||
                !(fileName.endsWith(".jpg") ||
                        fileName.endsWith(".jpeg") ||
                        fileName.endsWith(".png"))) {

            model.addAttribute("error", "Chỉ chấp nhận file ảnh (.jpg, .jpeg, .png)");
            return "food-add";
        }
        if (food.getPrice() < 0) {
            model.addAttribute("error", "Giá phải >= 0");
            return "food-add";
        }
        String uploadDir = "C:/RikkeiFood_Temp/";
        File dir = new File(uploadDir);
        if (!dir.exists()) {
            dir.mkdirs();
        }

        String filePath = uploadDir + fileName;

        try {
            file.transferTo(new File(filePath));
        } catch (IOException e) {
            e.printStackTrace();
            model.addAttribute("error", "Lỗi khi upload file!");
            return "food-add";
        }
        food.setImagePath(filePath);
        foodList.add(food);

        System.out.println("=== MÓN ĂN MỚI ===");
        System.out.println("Tên: " + food.getName());
        System.out.println("Danh mục: " + food.getCategory());
        System.out.println("Giá: " + food.getPrice());
        System.out.println("Ảnh: " + food.getImagePath());
        System.out.println("Tổng số món: " + foodList.size());

        model.addAttribute("success", "Thêm món thành công!");
        return "food-add";
    }
}