export interface User {
	userId: number;
	nickname: string;
	imgUrl: string;
}

export interface UserRankProfileProps {
	rank: number;
	level: number;
	exp: number;
	user: User;
}

export interface UserChallengeRankProfileProps {
	rank: number;
	similarity: number;
	user: User;
}

export interface MyRankProfileAPIResponse {
	userExpRanking: UserRankProfileProps;
}

export interface MyChallengeRankAPIResponse {
	userSimilarityRanking: UserChallengeRankProfileProps;
}

export interface UserRankingResponse {
	rankings: UserRankProfileProps[];
	currentPage: number;
	totalPages: number;
	totalItems: number;
}

export interface UserChallengeRankingResponse {
	rankings: UserChallengeRankProfileProps[];
	currentPage: number;
	totalPages: number;
	totalItems: number;
}

export interface ChallengeSimilarityRankProps {
	rank: number;
	path: string;
	nickname: string;
	level?: number;
	exp?: number;
	similarity?: number;
	userId: number;
}
