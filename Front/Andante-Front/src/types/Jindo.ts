export interface DateRangeButtonProps {
	dateRange: string;
	isActive: boolean;
	onClick: (e: React.MouseEvent<HTMLButtonElement>) => void;
}
export interface DateRangeCalendarProps {
	marker: "시작" | "종료";
	value: Date;
	onChange: (date: Date) => void;
	isOpen: boolean;
	setOpen: (isOpen: boolean) => void;
}

export interface JindoResponse {
	jindoList: {
		id: number;
		createdAt: string;
	}[];
}

export interface JindoCardSectionProps {
	startDate: Date;
	endDate: Date;
	jindoList: {
		id: number;
		createdAt: string;
	}[];
}

export interface DateRangeButtonSectionProps {
	setStartDate: React.Dispatch<React.SetStateAction<Date | null>>;
	setEndDate: React.Dispatch<React.SetStateAction<Date | null>>; // Date | null로 수정
	activeDateRange: string;
	setActiveDateRange: React.Dispatch<React.SetStateAction<string>>;
}

export interface DateRangeSectionProps {
	startDate: Date | null;
	endDate: Date | null;
	setStartDate: React.Dispatch<React.SetStateAction<Date | null>>;
	setEndDate: React.Dispatch<React.SetStateAction<Date | null>>;
	activeDateRange: string;
	setActiveDateRange: React.Dispatch<React.SetStateAction<string>>;
}

export interface UserBadgePros {
	badges: {
		id: number;
		userId: number;
		createdAt: string;
		title: string;
	}[];
}

export interface UserExpsProps {
	userExps: {
		id: number;
		userId: number;
		description: string;
		createdAt: string;
		exp: number;
	}[];
}

export interface JindoAccordionProps {
	title?: string;
	items?: UserExpsProps | UserBadgePros;
	onMouseEnter?: (event: React.MouseEvent<HTMLDivElement>) => void;
	startDate: Date | null;
	endDate: Date | null;
}

export interface MainProfileCardJindoListProps {
	weeklyJindoList: MainProfileCardJindoProps[];
}

export interface MainProfileCardJindoProps {
	createdAt: string;
	count: number;
}

export interface JindoStatisticProps {
	id: number;
	description: string;
	score: string;
}

export interface JingoWarningModalProps {
	message: string;
	onClose: (e: React.MouseEvent<HTMLButtonElement>) => void;
}

export interface JindoRecordProps {
	createdAt: string;
	isActived: boolean;
	index: number;
}
