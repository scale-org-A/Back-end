// src/hooks/useAggregateBadges.ts
import { useQueries } from "@tanstack/react-query";
import { getChallengeAvailableBadgesAPI } from "@/api/challenge";

export default function useAggregateBadges(challengeIds: number[]) {
	// 모든 챌린지의 뱃지 데이터를 useQueries로 병렬 호출
	const badgeQueries = useQueries({
		queries: challengeIds.map((id) => ({
			queryKey: ["availableBadges", id],
			queryFn: () => getChallengeAvailableBadgesAPI(id),
			enabled: !!id,
		})),
	});

	// 로딩 및 에러 처리
	const isLoading = badgeQueries.some((query) => query.isLoading);
	const error = badgeQueries.find((query) => query.error)?.error;

	// 각 챌린지에서 가져온 뱃지 배열들을 모두 합침
	const allBadges = badgeQueries.flatMap((query) => query.data || []);

	// badgeId를 기준으로 중복 제거
	const uniqueBadges = allBadges.filter(
		(badge, index, self) =>
			index === self.findIndex((b) => b.badgeId === badge.badgeId),
	);

	// candidateBadgeIds: 5,6,7 중 우선순위(5 → 6 → 7)로 하나만 선택
	const candidateBadgeIds = [5, 6, 7];
	const candidateBadgeFound = candidateBadgeIds.find((id) =>
		uniqueBadges.some((b) => b.badgeId === id),
	);
	const candidateBadge = candidateBadgeFound
		? uniqueBadges.find((b) => b.badgeId === candidateBadgeFound)
		: null;

	// 5,6,7에 해당하는 뱃지는 이미 선택되었으므로, 나머지 뱃지는 모두 포함
	const otherBadges = uniqueBadges.filter(
		(badge) => !candidateBadgeIds.includes(badge.badgeId),
	);

	// 최종 렌더링할 뱃지 목록: candidateBadge(있다면) + 나머지 뱃지
	const badgesToRender = candidateBadge
		? [candidateBadge, ...otherBadges]
		: uniqueBadges;

	return { badges: badgesToRender, isLoading, error };
}
