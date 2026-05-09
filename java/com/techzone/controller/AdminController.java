package com.techzone.controller;

import com.techzone.dao.OrderDAO;
import com.techzone.dao.ProductDAO;
import com.techzone.dao.UserDAO;
import com.techzone.dao.DiscountDAO;
import com.techzone.model.Product;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private ProductDAO productDAO;
    @Autowired
    private OrderDAO orderDAO;
    @Autowired
    private UserDAO userDAO;
    @Autowired
    private DiscountDAO discountDAO;

    @GetMapping
    public String getAdmin(
            @RequestParam(required = false, defaultValue = "dashboard") String tab,
            Model model) {

        model.addAttribute("tab", tab);
        model.addAttribute("totalProducts", productDAO.count());
        model.addAttribute("totalOrders", orderDAO.count());
        model.addAttribute("totalUsers", userDAO.count());

        
        if ("dashboard".equals(tab)) {
            model.addAttribute("totalRevenue", orderDAO.totalRevenue());
            model.addAttribute("revenueThisMonth", orderDAO.revenueThisMonth());
            model.addAttribute("revenueLastMonth", orderDAO.revenueLastMonth());
            model.addAttribute("ordersThisMonth", orderDAO.ordersThisMonth());
            model.addAttribute("topProducts", orderDAO.getTopSellingProducts());
        }

        switch (tab) {
            case "products":
                model.addAttribute("products", productDAO.getAll());
                break;
            case "orders":
                model.addAttribute("orders", orderDAO.getAll());
                break;
            case "users":
                model.addAttribute("users", userDAO.getAll());
                break;
            case "discounts":
                model.addAttribute("discounts", discountDAO.getAllDiscounts());
                break;
        }

        return "admin";
    }

    @PostMapping
    public String postAdmin(
            @RequestParam(required = false, defaultValue = "") String action,
            @RequestParam(value = "image", required = false) MultipartFile image,
            HttpServletRequest req) {

        String redirectTab = "dashboard";

        switch (action) {
            case "addProduct": {
                Product p = buildProduct(req);
                if (image != null && !image.isEmpty()) {
                    p.setImageUrl(saveImage(image, req));
                }
                productDAO.insert(p);
                redirectTab = "products";
                break;
            }
            case "editProduct": {
                Product p = buildProduct(req);
                p.setId(Integer.parseInt(req.getParameter("id")));
                if (image != null && !image.isEmpty()) {
                    p.setImageUrl(saveImage(image, req));
                } else {
                    p.setImageUrl(req.getParameter("oldImageUrl"));
                }
                productDAO.update(p);
                redirectTab = "products";
                break;
            }
            case "deleteProduct": {
                productDAO.delete(Integer.parseInt(req.getParameter("id")));
                redirectTab = "products";
                break;
            }
            case "updateOrderStatus": {
                orderDAO.updateStatus(
                        Integer.parseInt(req.getParameter("id")),
                        req.getParameter("status"));
                redirectTab = "orders";
                break;
            }
            case "deleteUser": {
                userDAO.delete(Integer.parseInt(req.getParameter("id")));
                redirectTab = "users";
                break;
            }
            case "addDiscount": {
                String code = req.getParameter("code");
                long discountAmount = Long.parseLong(req.getParameter("discountAmount").replace(".", "").replace(",", ""));
                int discountPercent = Integer.parseInt(req.getParameter("discountPercent"));
                discountDAO.addDiscount(code, discountAmount, discountPercent);
                redirectTab = "discounts";
                break;
            }
            case "editDiscount": {
                int id = Integer.parseInt(req.getParameter("id"));
                String code = req.getParameter("code");
                long discountAmount = Long.parseLong(req.getParameter("discountAmount").replace(".", "").replace(",", ""));
                int discountPercent = Integer.parseInt(req.getParameter("discountPercent"));
                boolean isActive = "true".equals(req.getParameter("isActive"));
                discountDAO.updateDiscount(id, code, discountAmount, discountPercent, isActive);
                redirectTab = "discounts";
                break;
            }
            case "deleteDiscount": {
                discountDAO.deleteDiscount(Integer.parseInt(req.getParameter("id")));
                redirectTab = "discounts";
                break;
            }
        }

        return "redirect:/admin?tab=" + redirectTab;
    }

    private Product buildProduct(HttpServletRequest req) {
        Product p = new Product();
        p.setName(req.getParameter("name"));
        p.setCategory(req.getParameter("category"));
        p.setBrand(req.getParameter("brand"));
        String priceStr = req.getParameter("price").replace(".", "").replace(",", "");
        p.setPrice(Long.parseLong(priceStr));
        String oldP = req.getParameter("oldPrice");
        if (oldP != null && !oldP.isBlank()) {
            p.setOldPrice(Long.parseLong(oldP.replace(".", "").replace(",", "")));
        }
        p.setDescription(req.getParameter("description"));
        p.setSpecs(req.getParameter("specs"));
        p.setEmoji(req.getParameter("emoji"));
        p.setBadge(req.getParameter("badge"));
        String stockStr = req.getParameter("stock");
        p.setStock(stockStr != null && !stockStr.isBlank() ? Integer.parseInt(stockStr) : 0);
        return p;
    }

    private String saveImage(MultipartFile file, HttpServletRequest req) {
        try {
            String fileName = UUID.randomUUID().toString() + "_" + file.getOriginalFilename();
            
            
            String uploadDir = req.getServletContext().getRealPath("/") + "uploads";
            File dir = new File(uploadDir);
            if (!dir.exists()) dir.mkdirs();

            Path path = Paths.get(uploadDir + File.separator + fileName);
            Files.copy(file.getInputStream(), path, StandardCopyOption.REPLACE_EXISTING);
            
            
            try {
                String projectPath = System.getProperty("user.dir");
                String srcUploadDir = projectPath + File.separator + "src" + File.separator + "main" + File.separator + "resources" + File.separator + "META-INF" + File.separator + "resources" + File.separator + "uploads";
                File srcDir = new File(srcUploadDir);
                if (!srcDir.exists()) srcDir.mkdirs();
                Path srcPath = Paths.get(srcUploadDir + File.separator + fileName);
                Files.copy(file.getInputStream(), srcPath, StandardCopyOption.REPLACE_EXISTING);
            } catch (Exception e) {
                System.err.println("Could not save to src/resources: " + e.getMessage());
            }

            return "uploads/" + fileName;
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }
}
