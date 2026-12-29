// TagProps.ts
export interface TagItem {
	tagId: number;
	tagName: string;
}
export interface TagProps {
	tag: TagItem; // tagObj
	isSelected?: boolean;
	onClick?: (tagId: number) => void;
}

export interface ChallengeFilteringTagProps {
	onTagClick: (tag: number, category: string) => void;
	selectedTags: SelectedTagsType;
	onReset?: () => void;
}

export interface SelectedTagsType {
	difficulty: number[];
	instrument: number[];
	mood: number[];
	composer: number[];
}
