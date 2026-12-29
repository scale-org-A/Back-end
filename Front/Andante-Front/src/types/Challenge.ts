// 중첩 객체를 위한 인터페이스
export interface Mood {
	moodId: number;
	type: string;
}

export interface Song {
	songId: number;
	songTitle: string;
	composerId: number;
	composerName: string;
	instrumentId: number;
	instrumentName: string;
	level: number;
	audioUrl?: string;
	sheetUrl?: string;
	sheetTitle?: string;
	performer?: string;
	moods: Mood[];
	runtime: number;
}

// 전체 챌린지 객체를 나타내는 인터페이스
export interface Challenge {
	challengeId: number;
	challengeTitle: string;
	song: Song;
	likes: number;
	url: string;
	isLiked: boolean;
	similarity?: number;
}

// 랭킹 챌린지 리스트 렌더링 시 사용
export interface ChallengeRankListProps {
	challenges: ChallengesAPIResponse[];
	imgUrl: string;
}

// 챌린지 리스트 렌더링 시 사용
export interface ChallengeListProps {
	title: string;
	challenges: ChallengesAPIResponse[];
	imgUrl: string;
	isDaily: boolean;
}

// 챌린지 카드 컴포넌트에 사용되는 인터페이스
export interface ChallengeCardProps {
	challengeId: number;
	challengeTitle: string;
	song: Song;
	likes: number;
	url: string;
	isLiked?: boolean;
	similarity?: number;
	challengeImgUrl: string;
}

// 챌린지 랭크 카드 컴포넌트에 사용되는 인터페이스
export interface ChallengeRankCardProps {
	challengeId: number;
	rank: number;
	challengeTitle: string;
	song: Song;
	likes: number;
	url: string;
	isLiked: boolean;
	similarity?: number;
	challengeImgUrl: string;
}

// 챌린지 기록 제목 컴포넌트에 사용되는 인터페이스
export interface ChallengeRecordTitleProps {
	songTitle: string;
	nickname: string;
	selectedOption: string;
	onSelectChange: (option: string) => void;
}

// 챌린지 기록 테이블 컴포넌트에 사용되는 인터페이스
export interface ChallengeRecordTableProps {
	title: string;
	items: {
		recordId: string;
		createdAt?: string;
		description?: string;
		similarity?: number;
		score?: number | string;
	}[];
}

export interface ChallengeStatisticTableProps {
	items: {
		recordId?: string;
		description?: string;
		score?: string;
	}[];
}

// 챌린지 헤더 컴포넌트에 사용되는 인터페이스
export interface ChallengeHeaderProps {
	challengeId: number;
	challengeTitle: string;
	composerName: string;
	level: number;
	moods: Mood[];
	likes: number;
	isLiked: boolean;
	runtime: number;
	challengeImgUrl: string;
	onLike?: () => void;
}

// 챌린지 보상 컴포넌트에 사용되는 인터페이스
export interface ChallengeRewardsProps {
	challengeId: number;
	exp: number;
}

// 챌린지 유사도 결과 컴포넌트에 사용되는 인터페이스
export interface ChallengeSimilarityResultProps {
	nickname: string;
	pitchSimilarities: number[];
	tempoSimilarities: number[];
	similarity: string;
	videoUrl: string;
}

// 챌린지 AI 분석 코멘트 컴포넌트에 사용되는 인터페이스
export interface ChallengeAiAnalysisCommentProps {
	title: string;
	comment: string;
}

// 챌린지 업로드 타이틀 컴포넌트에 사용되는 인터페이스
export interface ChallengeUploadTitleProps {
	boldText: string;
	text: string;
}

// 챌린지 기록 페이지 통합
export interface ChallengeRecordProps {
	songTitle: string;
	nickName: string;
	records: ChallengeRecordScoreProps[];
}
export interface ChallengeRecordScoreProps {
	recordId: string;
	createdAt: string;
	similarity: number;
}

export interface ChallengeLineProps {
	records: ChallengeRecordScoreProps[];
}

// 인기 챌린지 response 타입 인터페이스
export interface ChallengesRankingAPIResponse {
	startTime: string;
	endTime: string;
	challenges: ChallengesAPIResponse[];
}

// Challenge 메인 추천페이지 Repsonse 타입 인터페이스
export interface ChallengeRecommendAPIResponse {
	recommendedChallenges: ChallengesAPIResponse[];
	todayChallenges: ChallengesAPIResponse[];
	popularChallenges: ChallengesRankingAPIResponse;
}

// Challenge 페이지 전체 페이지 Repsonse 타입 인터페이스
export interface ChallengePageAPIResponse {
	maxId: number;
	challenges: ChallengesAPIResponse[];
	hasMore: boolean;
	totalCount?: number;
}

// Challenge Search 페이지 Response 타입 인터페이스
export interface ChallengeSearchPageAPIResponse {
	maxId: number;
	challenges: ChallengesAPIResponse[];
	hasMore: boolean;
	totalCount: number;
}

/* Challenge 페이지 챌린지 Response 타입 인터페이스 */
export interface ChallengesAPIResponse {
	challengeId: number;
	challengeImgUrl: string;
	challengeTitle: string;
	isLiked: boolean;
	likes: number;
	maxSimilarity?: number;
	song: Song;
}

/* ChallengeDetail Response 타입 인터페이스 */
export interface ChallengeDetailMyRecords {
	recordId: number;
	userId: number;
	userName?: string;
	similarity: number;
	createdAt: string;
	aiFeedback?: string;
}

export interface ChallengeDetailBadges {
	badgeId: number;
	badgeTitle: string;
	badgeDescription: string;
	badgeImgUrl: string;
	exp: number;
}

export interface ChallengeDetailAPIResponse {
	challengeId: number;
	challengeDescription: string;
	challengeImgUrl: string;
	challengeTitle: string;
	challengers: number;
	isLiked: boolean;
	likes: number;
	myRecords?: ChallengeDetailMyRecords;
	badges?: ChallengeDetailBadges[];
	song: Song;
	wholeRecords?: ChallengeDetailMyRecords[];
}

// 챌린지 악보 Props
export interface ChallengeSheetProps {
	songTitle: string;
	sheetUrl: string;
}

// 챌린지 참가 섹션 Props
export interface ChallengeParticipationProps {
	participantCount: number;
	challengeDetailData: ChallengeDetailAPIResponse;
}

// 무드, 악기, 작곡가, 커서(maxId) 등이 필요한 경우
export interface FilteringChallengesParams {
	mood?: number[]; // 없으면 빈 배열 또는 undefined
	instrument?: number[];
	level?: number[];
	composer?: number[];
	maxId?: number; // 없으면 0 또는 undefined
}

// 챌린지 최근 기록 차트 Props
export interface ChallengeRecordsProps {
	challengeId: number;
}

export interface ChallengeRecordHistogramProps {
	userId: number;
	similarity: number;
}
