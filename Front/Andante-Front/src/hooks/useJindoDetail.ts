import { useState, useMemo, useEffect, useCallback } from "react";
import { useQuery, useQueryClient } from "@tanstack/react-query";
import { useNavigate } from "react-router-dom";
import { useToast } from "./use-toast";
import {
	GetJindoStatisticRecord,
	GetMyBadgeRecord,
	GetMyExpRecord,
	GetMyjindoList,
} from "@/api/jindo";
import {
	JindoStatisticProps,
	UserBadgePros,
	UserExpsProps,
	JindoResponse,
} from "@/types/Jindo";
import useUserStore from "@/lib/store/userStore";

const useJindoDetail = () => {
	const user = useUserStore((state) => state.user);
	const { toast } = useToast();
	const userId = user?.id;
	const navigate = useNavigate();
	const queryClient = useQueryClient();
	const today = useMemo(() => new Date(), []);
	const lastMonth = new Date(today);
	lastMonth.setMonth(today.getMonth() - 1);
	const maxDateDifference = 3 * 365 * 24 * 60 * 60 * 1000;

	const [startDate, setStartDate] = useState<Date | null>(
		new Date(today.getFullYear(), today.getMonth() - 1, today.getDate() + 1),
	);
	const [endDate, setEndDate] = useState<Date | null>(new Date());
	const [activeDateRange, setActiveDateRange] = useState("1개월");
	const [showWarningModal, setShowWarningModal] = useState(false);
	const [isHovered, setIsHovered] = useState(false); // 호버 상태 추가

	const handleCloseWarning = useCallback(() => {
		setShowWarningModal(false);

		const newStartDate = new Date(
			today.getFullYear(),
			today.getMonth() - 1,
			today.getDate() + 1,
		);
		const newEndDate = new Date();

		setStartDate(newStartDate);
		setEndDate(newEndDate);
		setActiveDateRange("1개월");

		queryClient.refetchQueries({
			queryKey: ["jindo", userId, newStartDate, newEndDate],
		});
		queryClient.refetchQueries({
			queryKey: ["statistics", userId, newStartDate, newEndDate],
		});
	}, [today, queryClient, userId]);
	useEffect(() => {
		if (
			startDate &&
			endDate &&
			(startDate > endDate ||
				endDate.getTime() - startDate.getTime() > maxDateDifference ||
				endDate >=
					new Date(
						today.getFullYear(),
						today.getMonth(),
						today.getDate() + 1,
					) ||
				startDate >
					new Date(today.getFullYear(), today.getMonth(), today.getDate() + 1))
		) {
			toast({
				title: "날짜 범위 오류",
				description: "올바른 날짜 범위를 골라주세요",
				variant: "success",
			});
			handleCloseWarning();
		}
	}, [startDate, endDate, maxDateDifference, today, toast, handleCloseWarning]);

	// 호버 상태에 따라 EXP와 Badge 정보의 enabled 값을 동적으로 변경
	const {
		data: expData,
		refetch: refetchExp,
		isLoading: expLoading,
	} = useQuery<UserExpsProps>({
		queryKey: ["exp", userId],
		queryFn: GetMyExpRecord,
		enabled: isHovered, // 호버 상태일 때만 enabled
		staleTime: 60 * 60 * 1000,
	});

	const {
		data: badgeData,
		refetch: refetchBadge,
		isLoading: badgeLoading,
	} = useQuery<UserBadgePros>({
		queryKey: ["Badge", userId],
		queryFn: GetMyBadgeRecord,
		enabled: isHovered, // 호버 상태일 때만 enabled
		staleTime: 60 * 60 * 1000,
	});

	const { data: statisticsData, isLoading: statisticLoading } = useQuery<
		JindoStatisticProps[]
	>({
		queryKey: ["statistics", userId, startDate, endDate],
		queryFn: () =>
			GetJindoStatisticRecord(
				userId,
				startDate ? new Date(startDate.setHours(0, 0, 0, 0)) : lastMonth,
				endDate ? new Date(endDate.setHours(23, 59, 59, 999)) : new Date(),
			),
		staleTime: 60 * 60 * 1000,
	});

	const { data, isLoading: jindoLoading } = useQuery<JindoResponse>({
		queryKey: ["jindo", userId, startDate, endDate],
		queryFn: () =>
			GetMyjindoList(
				userId,
				startDate ? new Date(startDate.setHours(0, 0, 0, 0)) : lastMonth,
				endDate ? new Date(endDate.setHours(23, 59, 59, 999)) : new Date(),
			),
		staleTime: 60 * 60 * 1000,
	});

	// 날짜가 변경되면 데이터를 지연 로딩
	useEffect(() => {
		if (startDate && endDate) {
			refetchExp();
			refetchBadge();
		}
	}, [startDate, endDate, refetchExp, refetchBadge, queryClient, userId]);

	return {
		expData,
		badgeData,
		statisticsData,
		data,
		expLoading,
		badgeLoading,
		statisticLoading,
		jindoLoading,
		startDate,
		endDate,
		setStartDate,
		setEndDate,
		activeDateRange,
		setActiveDateRange,
		refetchExp,
		refetchBadge,
		setIsHovered, // 부모 컴포넌트에서 호버 상태를 관리할 수 있도록 제공
		isHovered, // 현재 호버 상태 제공
	};
};

export default useJindoDetail;
