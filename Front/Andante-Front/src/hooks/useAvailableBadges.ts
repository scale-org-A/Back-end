import { useQuery } from '@tanstack/react-query';
import { getChallengeAvailableBadgesAPI } from '@/api/challenge';

export default function useAvailableBadges(challengeId: number) {
    return useQuery({
        queryKey: ['availableBadges', challengeId],
        queryFn: () => getChallengeAvailableBadgesAPI(challengeId),
        enabled: !!challengeId,
    });
}