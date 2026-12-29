export interface InstrumentSectionProps {
	selected: number[];
	onValueChange: (value: number[]) => void;
	onNext: () => void;
	onSkip: () => void;
}

export interface ComposerSectionProps {
	selected: number[];
	onValueChange: (value: number[]) => void;
	onNext: () => void;
	onBack: () => void;
	onSkip: () => void;
}

export interface MoodSectionProps {
	selected: number[];
	onValueChange: (value: number[]) => void;
	onBack: () => void;
	onSubmit: () => void;
}
