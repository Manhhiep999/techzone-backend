package com.techzone.controller;

import com.techzone.dao.DiscountDAO;
import com.techzone.dao.OrderDAO;
import com.techzone.dao.ProductDAO;
import com.techzone.model.CartItem;
import com.techzone.model.Discount;
import com.techzone.model.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/checkout")
public class CheckoutController {

    @Autowired
    private OrderDAO orderDAO;
    @Autowired
    private ProductDAO productDAO;
    @Autowired
    private DiscountDAO discountDAO;

    @SuppressWarnings("unchecked")
    private List<CartItem> getCart(HttpSession session) {
        List<CartItem> cart = (List<CartItem>) session.getAttribute("cart");
        return cart != null ? cart : new ArrayList<>();
    }

    private void enrichCart(List<CartItem> cart) {
        for (CartItem item : cart) {
            if (item.getProduct() == null) {
                try {
                    item.setProduct(productDAO.getById(item.getProductId()));
                } catch (Exception ignored) {
                }
            }
        }
    }

    @GetMapping
    public String getCheckout(HttpSession session, Model model) {
        List<CartItem> cart = getCart(session);
        if (cart.isEmpty()) {
            return "redirect:/cart";
        }
        enrichCart(cart);
        model.addAttribute("cart", cart);
        long total = cart.stream().mapToLong(CartItem::getSubtotal).sum();
        long discountAmount = 0;
        Discount discount = (Discount) session.getAttribute("appliedDiscount");
        if (discount != null) {
            discountAmount = discount.calculateDiscount(total);
            model.addAttribute("appliedDiscount", discount);
            model.addAttribute("discountAmount", discountAmount);
        }
        String discountError = (String) session.getAttribute("discountError");
        if (discountError != null) {
            model.addAttribute("discountError", discountError);
            session.removeAttribute("discountError");
        }
        model.addAttribute("total", total);
        model.addAttribute("finalTotal", Math.max(0, total - discountAmount));
        return "checkout";
    }

    @PostMapping("/apply-discount")
    public String applyDiscount(@RequestParam String code, HttpSession session) {
        if (code == null || code.isBlank()) {
            session.removeAttribute("appliedDiscount");
            return "redirect:/checkout";
        }
        Discount d = discountDAO.getDiscountByCode(code.trim().toUpperCase());
        if (d != null) {
            session.setAttribute("appliedDiscount", d);
        } else {
            session.setAttribute("discountError", "Mã giảm giá không hợp lệ hoặc đã khóa!");
        }
        return "redirect:/checkout";
    }

    @PostMapping
    public String postCheckout(
            @RequestParam(required = false) String fullName,
            @RequestParam(required = false) String phone,
            @RequestParam(required = false) String address,
            @RequestParam(required = false) String note,
            HttpServletRequest req,
            HttpSession session,
            Model model) {

        User user = (User) session.getAttribute("currentUser");
        List<CartItem> cart = getCart(session);

        if (cart.isEmpty()) {
            return "redirect:/cart";
        }
        enrichCart(cart);

        if (fullName == null || fullName.isBlank() || phone == null || phone.isBlank() || address == null
                || address.isBlank()) {
            model.addAttribute("error", "Vui lòng điền đầy đủ thông tin giao hàng!");
            model.addAttribute("cart", cart);
            long total = cart.stream().mapToLong(CartItem::getSubtotal).sum();
            model.addAttribute("total", total);
            model.addAttribute("finalTotal", total);
            return "checkout";
        }

        try {
            Discount discount = (Discount) session.getAttribute("appliedDiscount");
            String discountCode = null;
            long discountAmount = 0;
            long total = cart.stream().mapToLong(CartItem::getSubtotal).sum();
            if (discount != null) {
                discountCode = discount.getCode();
                discountAmount = discount.calculateDiscount(total);
            }
            
            int orderId = orderDAO.createOrder(user.getId(), fullName, phone, address, note, cart, discountCode, discountAmount);
            session.removeAttribute("cart");
            session.removeAttribute("appliedDiscount");
            return "redirect:/orders?success=" + orderId;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
