import {
	ChallengeCardProps,
	ChallengeDetailAPIResponse,
	ChallengeRecordProps,
	ChallengePageAPIResponse,
	ChallengeRecommendAPIResponse,
	ChallengeSearchPageAPIResponse,
	FilteringChallengesParams,
	ChallengesRankingAPIResponse,
	ChallengeRecordHistogramProps,
} from "@/types/Challenge";
import localAxios from "./http-commons";
import { JindoStatisticProps } from "@/types/Jindo";
import { BadgeDetailAPIResponse } from "@/types/Badge.ts";
import { RecordDTO } from "@/types/Record.ts";

export const getChallengeAPI = async (
	challengeId: string,
): Promise<ChallengeDetailAPIResponse> => {
	const response = await localAxios.get<ChallengeDetailAPIResponse>(
		`challenges/${challengeId}`,
	);
	return response.data;
};

/**
 * maxId가 없으면 첫 페이지(초기 20개 등),
 * maxId가 있으면 `challenges?cursor=${maxId}`로 다음 페이지 요청
 */
export const getChallengesPageAPI = async (
	maxId: number,
): Promise<ChallengePageAPIResponse> => {
	// maxId가 없으면 그냥 "challenges" 엔드포인트
	// maxId가 있으면 "?cursor={maxId}"로 다음 페이지
	const url = maxId > 0 ? `challenges?cursor=${maxId}` : "challenges";

	const response = await localAxios.get<ChallengePageAPIResponse>(url);
	return response.data;
};

export const getChallengesRecoomendAPI =
	async (): Promise<ChallengeRecommendAPIResponse> => {
		const response = await localAxios.get<ChallengeRecommendAPIResponse>(
			"/challenges/recommendations",
		);
		return response.data;
	};

export const getMyChallengingAPI =
	async (): Promise<ChallengePageAPIResponse> => {
		const response = await localAxios.get<ChallengePageAPIResponse>(
			"/challenges/me/challenging",
		);
		return response.data;
	};

export async function getFilteringChallengesPageAPI({
	level,
	mood,
	instrument,
	composer,
	maxId,
}: FilteringChallengesParams): Promise<ChallengePageAPIResponse> {
	// URLSearchParams를 사용해 조건부 파라미터를 만들자
	const params = new URLSearchParams();

	if (level && level.length > 0) {
		params.set("level", level.join(","));
	}

	if (mood && mood.length > 0) {
		params.set("mood", mood.join(","));
	}
	if (instrument && instrument.length > 0) {
		params.set("instrument", instrument.join(","));
	}
	if (composer && composer.length > 0) {
		params.set("composer", composer.join(","));
	}
	if (maxId && maxId > 0) {
		params.set("cursor", String(maxId));
	}

	const url = `challenges?${params.toString()}`;
	// 예: "challenges?mood=1,2&instrument=1,2,3&cursor=5"

	// 실제 요청
	const response = await localAxios.get<ChallengePageAPIResponse>(url);
	return response.data;
}

export const getChallengesRecordAPI = async (
	challengeId: number,
	userId: number,
): Promise<ChallengeRecordProps> => {
	const response = await localAxios.get<ChallengeRecordProps>(
		`/challenges/${challengeId}/records/${userId}`,
	);
	return response.data;
};

export const getChallengeRecordStatAPI = async (
	challengeId: number,
	userId: number,
) => {
	const response = await localAxios.get<JindoStatisticProps[]>(
		`challenges/${challengeId}/records/${userId}/statistic`,
	);
	return response.data;
};

export const getChallengeSearchAPI = async (
	keyword: string,
	searchWhat: string,
	maxId: number,
): Promise<ChallengeSearchPageAPIResponse> => {
	const url =
		maxId > 0
			? `challenges/search/${searchWhat}?keyword=${keyword}&cursor=${maxId}`
			: `challenges/search/${searchWhat}?keyword=${keyword}`;

	const response = await localAxios.get<ChallengeSearchPageAPIResponse>(url);
	return response.data;
};

export const postChallengeLikeAPI = async (
	challengeId: number,
): Promise<void> => {
	const response = await localAxios.post(`/challenges/${challengeId}/like`);
	if (response.status === 429) {
		throw new Error("너무 많이 시도하고 있어요. 2초 후에 다시 시도해주세요!");
	}
	if (!(response.status === 201 || response.status === 200)) {
		throw new Error("챌린지 좋아요 처리 실패");
	}
	/* eslint-disable no-useless-return */
	return;
};

export const getSearchRankChallengesAPI = async () => {
	const response = await localAxios.get<ChallengesRankingAPIResponse>(
		"challenges/popular",
	);
	return response.data;
};

// 챌린지별 모든 참여 유저의 최고 기록을 가져오는 API
export const getChallengeMaxUserSimilarity = async (challengeId: number) => {
	const response = await localAxios.get<ChallengeRecordHistogramProps[]>(
		`/challenges/${challengeId}/user-max-similarity`,
	);
	return response.data;
};

// 챌린지의 획득 가능한 뱃지 목록을 가져오는 API
export const getChallengeAvailableBadgesAPI = async (challengeId: number) => {
	const response = await localAxios.get<BadgeDetailAPIResponse[]>(
		`/badges/${challengeId}/available-badges`,
	);
	return response.data;
};

export const getRecentChallengeRecordsAPI = async (challengeId: number) => {
	const response = await localAxios.get<RecordDTO[]>(
		`/challenges/${challengeId}/me/records`,
	);
	return response.data;
};

export const getComposerChallengesAPI = async (
	songId: number,
	composerName: string,
) => {
	const response = await localAxios.get<ChallengeCardProps[]>(
		`/challenges/composer/${songId}?composerName=${composerName}`,
	);
	return response.data;
};

export const getChallengeByTitleAPI = async (title: string) => {
	const response = await localAxios.get<ChallengeCardProps>(
		`/challenges/search?title=${title}`,
	);
	return response.data;
};
