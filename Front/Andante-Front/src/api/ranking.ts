import localAxios from "./http-commons";
import {
	MyChallengeRankAPIResponse,
	MyRankProfileAPIResponse,
	UserChallengeRankingResponse,
	UserRankingResponse,
} from "@/types/UserRank";

export const getMyRankingAPI = async (): Promise<MyRankProfileAPIResponse> => {
	const response = await localAxios.get<MyRankProfileAPIResponse>(
		"rankings/exp/me",
	);
	return response.data;
};

export const getUserRankingAPI = async (): Promise<UserRankingResponse> => {
	const response = await localAxios.get<UserRankingResponse>("rankings/exp");
	return response.data;
};

export const getChallengeMyRankingAPI = async (
	challengeId: string,
): Promise<MyChallengeRankAPIResponse> => {
	const response = await localAxios.get<MyChallengeRankAPIResponse>(
		`rankings/${challengeId}/similarity/me`,
	);
	return response.data;
};

export const getChallengeUserRankingAPI = async (
	challengeId: string,
): Promise<UserChallengeRankingResponse> => {
	const response = await localAxios.get<UserChallengeRankingResponse>(
		`rankings/${challengeId}/similarity`,
	);
	return response.data;
};
