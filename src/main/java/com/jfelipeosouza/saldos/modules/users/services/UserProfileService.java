package com.jfelipeosouza.saldos.modules.users.services;

import java.util.Currency;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.jfelipeosouza.saldos.errors.BadRequestException;
import com.jfelipeosouza.saldos.errors.ConflictException;
import com.jfelipeosouza.saldos.errors.ResourceNotFoundException;
import com.jfelipeosouza.saldos.modules.users.in.requests.CreateProfileRequest;
import com.jfelipeosouza.saldos.modules.users.in.requests.UpdateProfileRequest;
import com.jfelipeosouza.saldos.modules.users.models.UserModel;
import com.jfelipeosouza.saldos.modules.users.models.UserProfileModel;
import com.jfelipeosouza.saldos.modules.users.out.UserProfileDTO;
import com.jfelipeosouza.saldos.modules.users.repository.UserProfileRepository;

@Service
public class UserProfileService {

    private static final Set<String> ISO_CURRENCY_CODES = Currency.getAvailableCurrencies().stream()
        .map(Currency::getCurrencyCode)
        .collect(Collectors.toUnmodifiableSet());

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
    public UserProfileDTO createCurrentProfile(CreateProfileRequest request) {
        UserModel user = currentUserService.requireCurrentUser();
        if (userProfileRepository.existsById(user.getId())) {
            throw new ConflictException("A profile for this user already exists");
        }

        UserProfileModel profile = userProfileRepository.save(new UserProfileModel(
            user,
            request.name(),
            request.occupation(),
            request.gender(),
            validatedCurrency(request.currency()),
            request.birthday()
        ));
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

        if (!request.isNameProvided()
            && !request.isOccupationProvided()
            && !request.isGenderProvided()
            && !request.isCurrencyProvided()
            && !request.isBirthdayProvided()) {
            throw new BadRequestException("At least one profile field must be provided");
        }
        if (request.isNameProvided()) {
            if (request.getName() == null || request.getName().isBlank()) {
                throw new BadRequestException("name must not be blank");
            }
            profile.setName(request.getName());
        }
        if (request.isOccupationProvided()) {
            profile.setOccupation(request.getOccupation());
        }
        if (request.isGenderProvided()) {
            profile.setGender(request.getGender());
        }
        if (request.isCurrencyProvided()) {
            if (request.getCurrency() == null) {
                throw new BadRequestException("currency must not be null");
            }
            profile.setCurrency(validatedCurrency(request.getCurrency()));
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
            profile.getOccupation(),
            profile.getGender(),
            profile.getCurrency(),
            profile.getBirthday()
        );
    }


    private String validatedCurrency(String currency) {
        String resolved = currency == null ? "BRL" : currency;
        if (!ISO_CURRENCY_CODES.contains(resolved)) {
            throw new BadRequestException("currency must be a valid ISO 4217 code");
        }
        return resolved;
    }
}
