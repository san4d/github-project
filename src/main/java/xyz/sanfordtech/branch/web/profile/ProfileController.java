package xyz.sanfordtech.branch.web.profile;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import xyz.sanfordtech.branch.profile_api.dtos.ProfileDto;
import xyz.sanfordtech.branch.profile_service.ProfileService;

@RestController
@RequestMapping("/profiles")
public class ProfileController {

	ProfileService profileService;

	public ProfileController(ProfileService profileService) {
		this.profileService = profileService;
	}

	@GetMapping("/{username}")
	public ProfileDto lookupProfile(
			@PathVariable 
			@Size(min = 1, max = 39, message = "Username may not be more than 39 characters")
			@Pattern(regexp = "^[a-zA-Z0-9-]+$", message = "Username may only contain alphanumeric characters and dashes (-)") 
			String username
	) {
		return profileService.lookupProfile(username);
	}
}
