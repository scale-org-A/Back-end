import { Skeleton } from "@/components/ui/skeleton";

export default function MyProfileSectionSkeleton() {
	return (
		<div className="space-y-6 p-5">
			{/* 프로필 섹션 스켈레톤 */}
			<div className="flex flex-col gap-4">
				<div className="flex items-center gap-4">
					{/* 프로필 이미지 자리 */}
					<Skeleton className="h-16 w-16 rounded-full" />
					<div className="flex flex-col space-y-2 flex-1">
						{/* 닉네임 자리 */}
						<Skeleton className="h-6 w-1/2" />
						{/* 기타 정보 자리 */}
						<Skeleton className="h-4 w-1/3" />
					</div>
					{/* 설정 아이콘 자리 */}
					<Skeleton className="h-6 w-6" />
				</div>
				{/* 팔로워, 팔로잉, 총 좋아요 자리 */}
				<div className="flex justify-around">
					<Skeleton className="h-4 w-16" />
					<Skeleton className="h-4 w-16" />
					<Skeleton className="h-4 w-16" />
				</div>
			</div>
			<Skeleton className="w-full h-8 rounded-md" />
			{/* 탭 버튼 스켈레톤 */}
			<div className="flex justify-around border-b pb-2">
				{[
					"내가 올린 영상",
					"좋아요한 영상",
					"진행중인 챌린지",
					"북마크한 챌린지",
				].map((_, idx) => (
					/* eslint-disable react/no-array-index-key */
					<Skeleton key={idx} className="h-6 w-20" />
				))}
			</div>
		</div>
	);
}
