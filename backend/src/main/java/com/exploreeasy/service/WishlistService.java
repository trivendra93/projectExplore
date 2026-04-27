package com.exploreeasy.service;



import com.exploreeasy.model.Destination;
import com.exploreeasy.model.User;
import com.exploreeasy.model.Wishlist;
import com.exploreeasy.repository.DestinationRepository;
import com.exploreeasy.repository.UserRepository;
import com.exploreeasy.repository.WishlistRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class WishlistService {

    private final WishlistRepository wishlistRepository;
    private final UserRepository     userRepository;
    private final DestinationRepository destinationRepository;

    public List<Wishlist> getWishlist(String userEmail) {
        User user = findUser(userEmail);
        return wishlistRepository.findByUserId(user.getId());
    }

    @Transactional
    public Wishlist addToWishlist(String userEmail, Long destinationId) {
        User user               = findUser(userEmail);
        Destination destination = findDestination(destinationId);

        if (wishlistRepository.existsByUserIdAndDestinationId(user.getId(), destinationId)) {
            throw new RuntimeException("Destination already in wishlist");
        }

        return wishlistRepository.save(Wishlist.builder()
                .user(user)
                .destination(destination)
                .build());
    }

    @Transactional
    public void removeFromWishlist(String userEmail, Long destinationId) {
        User user = findUser(userEmail);
        wishlistRepository.deleteByUserIdAndDestinationId(user.getId(), destinationId);
    }

    public boolean isWishlisted(String userEmail, Long destinationId) {
        User user = findUser(userEmail);
        return wishlistRepository.existsByUserIdAndDestinationId(user.getId(), destinationId);
    }

    private User findUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + email));
    }

    private Destination findDestination(Long id) {
        return destinationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Destination not found: " + id));
    }
}