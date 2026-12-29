import {BadgeDetailAPIResponse} from "@/types/Badge.ts";

export interface OauthLoginResponse {
	jwtToken: string;
	tokenType: string;
	expiresIn: number;
	newUser: boolean;
	badges?: BadgeDetailAPIResponse[];
}
