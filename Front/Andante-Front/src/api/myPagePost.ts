import localAxios from "./http-commons";
import { ChallengeCardProps } from "@/types/Challenge";
import { MyFeedsAPIResponse, MyPagePostCardProps } from "@/types/MyPage";

export const getMyPostAPI = async (): Promise<MyFeedsAPIResponse> => {
	const response = await localAxios.get<MyFeedsAPIResponse>("users/me/posts");
	return response.data;
};

export const getLikedPostAPI = async (): Promise<MyFeedsAPIResponse> => {
	const response = await localAxios.get<MyFeedsAPIResponse>(
		"/users/me/liked-posts",
	);
	return response.data;
};

export const getAnotherUserPostAPI = async (
	userId: number,
): Promise<MyFeedsAPIResponse> => {
	const response = await localAxios.get<MyFeedsAPIResponse>(
		`users/${userId}/posts`,
	);
	return response.data;
};

export const getParticipateChallengeAPI =
	async (): Promise<MyPagePostCardProps> => {
		const response = await localAxios.get<MyPagePostCardProps>(
			"/me/challenging",
		);
		return response.data;
	};

export const getBookMarkedChallengeAPI = async (): Promise<
	ChallengeCardProps[]
> => {
	const response = await localAxios.get<ChallengeCardProps[]>(
		"/challenges/me/likes",
	);
	return response.data;
};
