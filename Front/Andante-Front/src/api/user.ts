import localAxios from "./http-commons";
import { MyMainProfileReponse } from "@/types/User";
import { MyFollowingsAPIReponse, UserHeaderAPIResponse } from "@/types/MyPage";

export const getUserProfileAPI = async (): Promise<UserHeaderAPIResponse> => {
	const response = await localAxios.get<UserHeaderAPIResponse>("users/me");
	return response.data;
};

export const postUserPreferencesAPI = async (values: {
	instruments: number[];
	composers: number[];
	moods: number[];
}): Promise<void> => {
	const response = await localAxios.post("users/me/preferences", values);
	if (!(response.status === 200 || response.status === 201)) {
		throw new Error("선호도 처리 실패");
	}
};

export const getMyPageProfileAPI = async (): Promise<MyMainProfileReponse> => {
	const response = await localAxios.get<MyMainProfileReponse>(
		"users/me/profile",
	);
	return response.data;
};

export const getAnotherUserProfileAPI = async (
	userId: number,
): Promise<MyMainProfileReponse> => {
	const response = await localAxios.get<MyMainProfileReponse>(
		`users/${userId}/profile`,
	);
	return response.data;
};

export const getMyMainProfileAPI = async (): Promise<MyMainProfileReponse> => {
	const response = await localAxios.get<MyMainProfileReponse>("users/me/main");
	return response.data;
};

export const postUserFollowAPI = async (
	targetUserId: number,
): Promise<void> => {
	const response = await localAxios.post(`users/${targetUserId}/follow`);
	if (response.status === 429) {
		throw new Error("너무 많이 시도하고 있어요. 2초 후에 다시 시도해주세요!");
	}
	if (!(response.status === 201 || response.status === 200)) {
		throw new Error("팔로우 처리 실패");
	}
	/* eslint-disable no-useless-return */
	return;
};

export const postUserUnFollowAPI = async (
	targetUserId: number,
): Promise<void> => {
	const response = await localAxios.post(`users/${targetUserId}/unfollow`);
	if (response.status === 429) {
		throw new Error("너무 많이 시도하고 있어요. 2초 후에 다시 시도해주세요!");
	}
	if (!(response.status === 201 || response.status === 200)) {
		throw new Error("팔로우 처리 실패");
	}
	/* eslint-disable no-useless-return */
	return;
};

export const getFollowingsPageAPI = async (
	maxId: number,
): Promise<MyFollowingsAPIReponse> => {
	const url =
		maxId > 0 ? `users/me/followings?cursor=${maxId}` : "users/me/followings";

	const response = await localAxios.get<MyFollowingsAPIReponse>(url);
	return response.data;
};

export const getFollowersPageAPI = async (
	maxId: number,
): Promise<MyFollowingsAPIReponse> => {
	const url =
		maxId > 0 ? `users/me/followers?cursor=${maxId}` : "users/me/followers";

	const response = await localAxios.get<MyFollowingsAPIReponse>(url);
	return response.data;
};

export async function updateProfileAPI(nickname: string, image_path: string) {
	const response = await localAxios.patch("/users/me/profile", {
		nickname,
		image_path,
	});

	if (response.status !== 200) {
		throw new Error("프로필 업데이트 실패");
	}

	return response.data;
}
