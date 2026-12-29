import {BadgeDetailAPIResponse} from "@/types/Badge.ts";

export interface UploadIdleBoxProps {
    onFileSelect: (file: File) => void;
}

export interface PresignedUrlRequest {
    contentType: string;
    contentLength: number;
}

export interface PresignedUrlAPIResponse {
    presignedUrl: string;
    fileUrl: string;
}

export interface SimilarityRequestDTO {
    correlationId: string;
    videoUrl: string;
}

export interface SimilarityResponseDTO {
    correlationId: string;
    userId: number;
    challengeId: number;
    result: number;
    pitchSimilarities: number[];
    tempoSimilarities: number[];
    badges?: BadgeDetailAPIResponse[];
    videoUrl: string;
    recordId: number;
    error?: string;
    status?: 'success' | 'error';
    errorCode?: string;
}

export interface ShareBoxProps {
    isChallenge: boolean;
    videoUrl?: string;
    recordId?: number;
    songId?: number;
    instrumentId?: number;
    similarity?: number;
    onShare: (content: string, visibility: boolean) => Promise<void>;
}

export interface PostCreateRequestDTO {
    recordId?: number;
    songId?: number;
    instrumentId?: number;
    similarity?: number;
    videoUrl: string;
    posterUrl: string;
    content: string;
    visibility: boolean;
}

export interface PostCreateResponseDTO {
    postId: number;
    exp: number;
    badges?: BadgeDetailAPIResponse[];
}

export interface ChallengeUploadCompleteBoxProps {
    videoUrl: string;
}