import localAxios from "./http-commons";
import {
	FeedCardProps,
	FeedDetailCommentsAPIResponse,
	FeedLikeResponse,
} from "@/types/Feed";

export const getFeedDetailAPI = async (
	feedId: string,
): Promise<FeedCardProps> => {
	const response = await localAxios.get<FeedCardProps>(`posts/${feedId}`);
	return response.data;
};

export const getFeedListPageAPI = async (maxId: number) => {
	const url = maxId > 0 ? `feed?cursor=${maxId}` : "feed";
	const response = await localAxios.get(url);
	return response.data;
};

export const postFeedLikeAPI = async (
	feedId: string,
): Promise<FeedLikeResponse> => {
	const response = await localAxios.post(`/posts/${feedId}/likes`);
	if (response.status === 429) {
		throw new Error("너무 많이 시도하고 있어요. 2초 후에 다시 시도해주세요!");
	}
	if (!(response.status === 200 || response.status === 201)) {
		throw new Error("피드 좋아요 처리 실패");
	}
	/* eslint-disable no-useless-return */
	return response.data;
};

export const getFeedDetailCommentsAPI = async (
	feedId: string,
): Promise<FeedDetailCommentsAPIResponse> => {
	const response = await localAxios.get<FeedDetailCommentsAPIResponse>(
		`posts/${feedId}/comments`,
	);
	return response.data;
};

export const postFeedCommentLikeAPI = async (
	feedId: string,
	commentId: string,
): Promise<void> => {
	const response = await localAxios.post(
		`/posts/${feedId}/comments/${commentId}/likes`,
	);
	if (response.status === 429) {
		throw new Error("너무 많이 시도하고 있어요. 2초 후에 다시 시도해주세요!");
	}
	if (!(response.status === 200 || response.status === 201)) {
		throw new Error("댓글 좋아요 처리 실패");
	}
	return;
};

export async function postFeedCommentAPI(feedId: string, content: string) {
	const response = await localAxios.post(`/posts/${feedId}/comments`, {
		content,
	});

	if (!(response.status === 201 || response.status === 200)) {
		throw new Error("댓글 등록 실패");
	}

	return response.data;
}

export async function deleteFeedCommentAPI(
	feedId: string,
	commentId: string,
): Promise<void> {
	const response = await localAxios.delete(
		`/posts/${feedId}/comments/${commentId}`,
	);
	if (!(response.status === 200 || response.status === 204)) {
		throw new Error("댓글 삭제 실패");
	}
}

export async function editFeedContentAPI(
	feedId: number,
	content: string,
	isVisible: boolean,
) {
	const response = await localAxios.patch(`/posts/${feedId}`, {
		content,
		isVisible,
	});

	if (!(response.status === 201 || response.status === 200)) {
		throw new Error("피드 content 수정 실패");
	}

	return response.data;
}

export async function deleteFeedContentAPI(feedId: number) {
	const response = await localAxios.delete(`/posts/${feedId}`);
	if (!(response.status === 200 || response.status === 204)) {
		throw new Error("피드 삭제 실패");
	}
	return response.data;
}
