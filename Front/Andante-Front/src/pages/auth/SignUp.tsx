import { useNavigate } from "react-router";
import { useMutation } from "@tanstack/react-query";
import { useState } from "react";
import {
	InstrumentSection,
	ComposerSection,
	MoodSection,
} from "@/components/Preferences";
import { postUserPreferencesAPI } from "@/api/user";
import { useToast } from "@/hooks/use-toast";

export default function SignUp() {
	const [currentTab, setCurrentTab] = useState(0);
	const [values, setValues] = useState({
		instruments: [] as number[],
		composers: [] as number[],
		moods: [] as number[],
	});

	const { toast } = useToast();
	const navigate = useNavigate();

	const { mutate: postPreferences } = useMutation({
		mutationFn: () => postUserPreferencesAPI(values),
		onSuccess: () => {
			toast({
				title: "선호도 입력 성공",
				description: "선호도를 성공적으로 입력 처리되었습니다.",
				variant: "success",
			});
			navigate("/home");
		},
		onError: (error: unknown) => {
			toast({
				title: "선호도 입력 실패",
				description: "이미 선호도 입력을 하셨습니다.",
				variant: "destructive",
			});
		},
	});

	const handleValueChange = (
		key: "instruments" | "composers" | "moods",
		updatedArray: number[],
	) => {
		setValues((prev) => ({ ...prev, [key]: updatedArray }));
	};

	const handleSubmit = () => {
		postPreferences();
	};

	return (
		<div className="max-w-[400px] mx-auto">
			{currentTab === 0 && (
				<InstrumentSection
					selected={values.instruments}
					onValueChange={(updated) => handleValueChange("instruments", updated)}
					onNext={() => setCurrentTab(1)}
					onSkip={() => setCurrentTab(1)}
				/>
			)}
			{currentTab === 1 && (
				<ComposerSection
					selected={values.composers}
					onValueChange={(value) => handleValueChange("composers", value)}
					onNext={() => setCurrentTab(2)}
					onBack={() => setCurrentTab(0)}
					onSkip={() => setCurrentTab(2)}
				/>
			)}
			{currentTab === 2 && (
				<MoodSection
					selected={values.moods}
					onValueChange={(value) => handleValueChange("moods", value)}
					onBack={() => setCurrentTab(1)}
					onSubmit={handleSubmit}
				/>
			)}
		</div>
	);
}
