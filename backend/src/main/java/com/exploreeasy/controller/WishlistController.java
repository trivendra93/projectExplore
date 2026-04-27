package com.exploreeasy.controller;
import com.exploreeasy.model.Wishlist;
import com.exploreeasy.service.WishlistService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/wishlist")
@RequiredArgsConstructor
public class WishlistController {

    private final WishlistService wishlistService;

    // GET /api/wishlist — get current user's wishlist
    @GetMapping
    public ResponseEntity<List<Wishlist>> getWishlist(
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(wishlistService.getWishlist(userDetails.getUsername()));
    }

    // POST /api/wishlist/{destinationId} — add to wishlist
    @PostMapping("/{destinationId}")
    public ResponseEntity<Wishlist> addToWishlist(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long destinationId) {
        return ResponseEntity.ok(wishlistService.addToWishlist(
                userDetails.getUsername(), destinationId));
    }

    // DELETE /api/wishlist/{destinationId} — remove from wishlist
    @DeleteMapping("/{destinationId}")
    public ResponseEntity<Map<String, String>> removeFromWishlist(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long destinationId) {
        wishlistService.removeFromWishlist(userDetails.getUsername(), destinationId);
        return ResponseEntity.ok(Map.of("message", "Removed from wishlist"));
    }

    // GET /api/wishlist/check/{destinationId} — is this destination wishlisted?
    @GetMapping("/check/{destinationId}")
    public ResponseEntity<Map<String, Boolean>> checkWishlist(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long destinationId) {
        boolean wishlisted = wishlistService.isWishlisted(
                userDetails.getUsername(), destinationId);
        return ResponseEntity.ok(Map.of("wishlisted", wishlisted));
    }
}