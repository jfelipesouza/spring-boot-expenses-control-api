package com.jfelipeosouza.saldos.modules.users.services;

import java.time.LocalDate;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.jfelipeosouza.saldos.errors.BadRequestException;
import com.jfelipeosouza.saldos.errors.ConflictException;
import com.jfelipeosouza.saldos.errors.ResourceNotFoundException;
import com.jfelipeosouza.saldos.modules.users.in.UpdateProfileRequest;
import com.jfelipeosouza.saldos.modules.users.models.UserModel;
import com.jfelipeosouza.saldos.modules.users.models.UserProfileModel;
import com.jfelipeosouza.saldos.modules.users.out.UserProfileDTO;
import com.jfelipeosouza.saldos.modules.users.repository.UserProfileRepository;

@Service
public class UserProfileService {

    private final UserProfileRepository userProfileRepository;
    private final CurrentUserService currentUserService;

    public UserProfileService(
        UserProfileRepository userProfileRepository,
        CurrentUserService currentUserService
    ) {
        this.userProfileRepository = userProfileRepository;
        this.currentUserService = currentUserService;
    }

    @Transactional
    public UserProfileDTO createCurrentProfile(String name, LocalDate birthday) {
        UserModel user = currentUserService.requireCurrentUser();
        if (userProfileRepository.existsById(user.getId())) {
            throw new ConflictException("A profile for this user already exists");
        }

        UserProfileModel profile = userProfileRepository.save(new UserProfileModel(user, name, birthday));
        return toDto(profile);
    }

    @Transactional(readOnly = true)
    public UserProfileDTO getCurrentProfile() {
        UUID userId = currentUserService.requireCurrentUser().getId();
        return toDto(requireProfile(userId));
    }

    @Transactional
    public UserProfileDTO updateCurrentProfile(UpdateProfileRequest request) {
        UUID userId = currentUserService.requireCurrentUser().getId();
        UserProfileModel profile = requireProfile(userId);

        if (!request.isNameProvided() && !request.isBirthdayProvided()) {
            throw new BadRequestException("At least one profile field must be provided");
        }
        if (request.isNameProvided()) {
            if (request.getName() == null || request.getName().isBlank()) {
                throw new BadRequestException("name must not be blank");
            }
            profile.setName(request.getName());
        }
        if (request.isBirthdayProvided()) {
            profile.setBirthday(request.getBirthday());
        }

        return toDto(userProfileRepository.save(profile));
    }

    @Transactional
    public void deleteCurrentProfile() {
        UUID userId = currentUserService.requireCurrentUser().getId();
        userProfileRepository.delete(requireProfile(userId));
    }

    private UserProfileModel requireProfile(UUID userId) {
        return userProfileRepository.findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException("User profile not found"));
    }

    private UserProfileDTO toDto(UserProfileModel profile) {
        return new UserProfileDTO(
            profile.getName(),
            profile.getBirthday()
        );
    }
}
