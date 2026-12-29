// 댓글 관련 인터페이스
import { BadgeDetailAPIResponse } from "@/types/Badge.ts";

export interface FeedCommentProps {
	feedId?: string;
	commentId: number;
	userId: number;
	nickname: string;
	profileImage: string;
	content: string;
	likeCount: number;
	createdAt: string;
	liked: boolean;
}

export interface FeedDetailCommentsAPIResponse {
	postUserid: number;
	postUserProfileImage: string;
	postUserNickname: string;
	postContent: string;
	postCreatedAt: string;
	commentCount: number;
	comments: FeedCommentProps[];
	currentUserId: number;
	currentUserProfileImage: string;
	currentUserNickname: string;
}

export interface ChallengeSuggestionPromptProps {
	text: string;
	img?: string;
	onClick?: () => void;
}

export interface FeedListCardProps {
	postId: number;
	postUserId: number;
	nickname: string;
	profileImage: string;
	videoUrl: string;
	content: string;
	similarity?: number;
	isLiked?: boolean;
	likes: number;
	createdAt: string;
	commentsCount: number;
	isFollowing: boolean;
	composerName?: string;
	title?: string;
}

export interface FeedCardProps {
	postId: number;
	postUserId: number;
	nickname: string;
	profileImage: string;
	videoUrl: string;
	content: string;
	similarity?: number;
	isLiked?: boolean;
	likes: number;
	createdAt: string;
	commentsCount: number;
	mySimilarity?: number;
	myNickname?: string;
	myProfileImage?: string;
	song?: SongDetailProps;
	isFollowing: boolean;
	isVisible: boolean;
}

// 사용자 프로필 인터페이스 (포스트 작성자 정보를 포함; similarity 타입을 number로 통일)
export interface UserProfileProps {
	userId: number;
	nickname: string;
	profileImage: string;
	similarity: number;
}

// 노래 상세 정보 인터페이스 (새로운 JSON 구조에 맞춰 업데이트)
// 기존의 challengeId, imageURL, tags 대신 songId, title, runtime, level, moods 사용
export interface SongDetailProps {
	songId: number;
	composer: string;
	title: string;
	imageUrl: string;
	runtime: number;
	level: number;
	moods: {
		moodId: number;
		type: string;
	}[];
}

// 피드 상세 카드 인터페이스 (단순 래핑)
export interface FeedDetailCardProps {
	feedDetail: FeedCardProps;
}

// 피드 상세 사용자 프로필 인터페이스 (challengeId 제거하고 통합된 정보 사용)
export interface FeedDetailUserProfileProps {
	feedDetail: FeedCardProps;
}

// 피드 상세 노래 정보 인터페이스 (키 이름을 song으로 업데이트)
export interface FeedDetailSongProps {
	song: SongDetailProps;
}

// 피드 상세 비교(승리) 컴포넌트에 사용되는 인터페이스 (challengeId 제거)
export interface FeedDetailCompareVictoryProps {
	feedDetail: FeedCardProps;
	mySimilarity: number;
	yourSimilarity?: number;
}

export interface FeedLikeResponse {
	badges?: BadgeDetailAPIResponse[];
}

export interface FeedUploadCompleteBoxProps {
	file: File | null;
	onFileChange: (file: File) => void;
	status: "idle" | "complete";
}
