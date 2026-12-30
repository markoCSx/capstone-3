package org.yearup.service;

import org.springframework.stereotype.Service;
import org.yearup.models.Profile;
import org.yearup.repository.ProfileRepository;

@Service
public class ProfileService
{
    private final ProfileRepository profileRepository;

    public ProfileService(ProfileRepository profileRepository)
    {
        this.profileRepository = profileRepository;
    }

    public Profile create(Profile profile)
    {
        return this.profileRepository.save(profile);
    }

    public Profile getProfile (int userId)
    {
        Profile userProfile = this.profileRepository.findById(userId).orElse(null);
        if (userProfile == null) {
            Profile newUserProfile = new Profile();
            newUserProfile.setUserId(userId);
            return create(newUserProfile);
        }
        return userProfile;
    }

    public Profile updateProfile (int userId, Profile updatedProfile) {
        if (updatedProfile.getUserId() != 0 && updatedProfile.getUserId() != userId) {
            return null;
        }
        Profile userProfile = getProfile(userId);
        userProfile.setFirstName(updatedProfile.getFirstName());
        userProfile.setLastName(updatedProfile.getLastName());
        userProfile.setPhone(updatedProfile.getPhone());
        userProfile.setEmail(updatedProfile.getEmail());
        userProfile.setAddress(updatedProfile.getAddress());
        userProfile.setCity(updatedProfile.getCity());
        userProfile.setState(updatedProfile.getState());
        userProfile.setZip(updatedProfile.getZip());
        return create(userProfile);
    }

}
