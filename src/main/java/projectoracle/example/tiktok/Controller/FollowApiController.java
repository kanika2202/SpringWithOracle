
package projectoracle.example.tiktok.Controller;

import projectoracle.example.tiktok.Repository.FollowRepository;
import projectoracle.example.tiktok.Repository.UserRepository;
import projectoracle.example.tiktok.entity.Follow;
import projectoracle.example.tiktok.entity.User;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/follows")
public class FollowApiController {

    private final FollowRepository followRepository;
    private final UserRepository userRepository;

    public FollowApiController(
            FollowRepository followRepository,
            UserRepository userRepository) {

        this.followRepository = followRepository;
        this.userRepository = userRepository;
    }

    // GET: Check whether current user follows target user
    @GetMapping("/{userId}")
    public ResponseEntity<FollowResponse> getFollowStatus(
            @PathVariable Long userId,
            Authentication authentication) {

        User currentUser = getCurrentUser(authentication);

        boolean following =
                followRepository.existsByFollower_UserIdAndFollowing_UserId(
                        currentUser.getUserId(),
                        userId
                );

        return ResponseEntity.ok(
                new FollowResponse(
                        following,
                        "Follow status loaded",
                        followRepository.countByFollower_UserId(currentUser.getUserId())
                )
        );
    }

    // POST: Follow
    @PostMapping("/{userId}")
    @Transactional
    public ResponseEntity<FollowResponse> followUser(
            @PathVariable Long userId,
            Authentication authentication) {

        User currentUser = getCurrentUser(authentication);

        User targetUser = userRepository.findById(userId)
                .orElse(null);

        if (targetUser == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new FollowResponse(false, "User not found",
                            followRepository.countByFollower_UserId(currentUser.getUserId())));
        }

        if (currentUser.getUserId().equals(targetUser.getUserId())) {
            return ResponseEntity.badRequest()
                    .body(new FollowResponse(false,
                            "You cannot follow yourself",
                            followRepository.countByFollower_UserId(currentUser.getUserId())));
        }

        boolean alreadyFollowing =
                followRepository.existsByFollower_UserIdAndFollowing_UserId(
                        currentUser.getUserId(),
                        targetUser.getUserId()
                );

        if (!alreadyFollowing) {
            Follow follow = new Follow();
            follow.setFollower(currentUser);
            follow.setFollowing(targetUser);

            followRepository.saveAndFlush(follow);
        }

        return ResponseEntity.ok(
                new FollowResponse(
                        true,
                        "Followed successfully",
                        followRepository.countByFollower_UserId(currentUser.getUserId())
                )
        );
    }

    // DELETE: Unfollow
    @DeleteMapping("/{userId}")
    @Transactional
    public ResponseEntity<FollowResponse> unfollowUser(
            @PathVariable Long userId,
            Authentication authentication) {

        User currentUser = getCurrentUser(authentication);

        if (currentUser.getUserId().equals(userId)) {
            return ResponseEntity.badRequest()
                    .body(new FollowResponse(false,
                            "You cannot unfollow yourself",
                            followRepository.countByFollower_UserId(currentUser.getUserId())));
        }

        followRepository.unfollow(
                currentUser.getUserId(),
                userId
        );

        return ResponseEntity.ok(
                new FollowResponse(
                        false,
                        "Unfollowed successfully",
                        followRepository.countByFollower_UserId(currentUser.getUserId())
                )
        );
    }

    private User getCurrentUser(Authentication authentication) {

        if (authentication == null
                || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getPrincipal())) {

            throw new RuntimeException("User is not logged in");
        }

        return userRepository.findByUsername(authentication.getName())
                .orElseThrow(() ->
                        new RuntimeException("User not found"));
    }

    public record FollowResponse(
            boolean following,
            String message,
            long followingCount
    ) {}
}
