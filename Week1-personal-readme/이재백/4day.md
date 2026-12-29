# 📖 들어가며

리액트의 뛰어난 성능을 가능케 하는 핵심 개념 중 하나가 바로 **가상 돔(Virtual DOM)**입니다. 이 가상 돔에 대해 자세히 알아보겠습니다.

# DOM (Document Object Model)

웹 사이트에 접속하면 보이는 각각의 **요소(Element)**들이 모여 하나의 **문서(Document)**를 구성합니다. 이러한 문서의 구조를 프로그래밍 언어가 이해할 수 있도록 표현한 것이 **DOM**입니다.

![img1.daumcdn.jpg](https://prod-files-secure.s3.us-west-2.amazonaws.com/ea3c44fc-844e-4187-a085-e5e611ee52c2/b38b54d4-3f1e-47a5-b94e-39958fb28df9/img1.daumcdn.jpg)

**DOM의 구조**는 요소들을 트리(Tree) 형태로 표현하며, 각 요소에 해당하는 **노드(Node)**가 존재합니다. 개발자들은 DOM이 제공하는 **API**를 이용해 이 구조에 접근하고, 내용이나 스타일을 변경할 수 있습니다. 이러한 과정을 **DOM 조작**이라고 합니다.

---

### DOM 조작의 성능 비용

예를 들어, 웹 페이지의 특정 요소 색상을 변경하려면 해당 요소를 찾고 색상을 변경한 후, 그 변경 사항을 적용하기 위해 **리플로우(Reflow)**와 **리페인트(Repaint)**라는 과정이 필요합니다.

- **리플로우(Reflow)**: DOM의 구조나 레이아웃이 변경되면 브라우저는 새로운 레이아웃을 계산하고 화면을 다시 그립니다. 예를 들어, 요소의 크기나 위치가 변경될 때 발생합니다.
- **리페인트(Repaint)**: 요소의 색상이나 테두리 등 외양이 변경되면 브라우저는 해당 요소를 다시 그립니다.

# DOM Fragment

**DOM Fragment**와 **가상 돔(Virtual DOM)**은 리플로우와 리페인트를 최소화하여 성능을 향상시키는 공통된 목표를 가집니다.

- **DOM Fragment**는 `createDocumentFragment()` 메서드를 통해 여러 자식 노드를 한 번에 추가하여 실제 DOM에 적용할 수 있습니다.
- **가상 돔**은 DOM Fragment의 발전된 개념으로, **메모리에 추상화된 복사본**을 유지하여 변경사항을 효율적으로 적용합니다.

# 가상 돔 (Virtual DOM)

리액트는 렌더링이 발생할 때 **가상 돔(Virtual DOM)**을 생성하여 새로운 화면 내용을 미리 준비합니다. 가상 돔은 실제 DOM의 **가벼운 복사본**으로, **JavaScript 객체** 형태로 메모리에 존재합니다.

리액트는 **렌더링 이전과 이후의 화면 구조**를 가진 두 개의 가상 돔 객체를 유지하고, 이 두 객체를 **비교하여 변경된 부분만** 실제 DOM에 반영합니다.

## 가상 돔(Virtual DOM) 동작 원리

![img1.daumcdn.jpg](https://prod-files-secure.s3.us-west-2.amazonaws.com/ea3c44fc-844e-4187-a085-e5e611ee52c2/f0cc7d58-65c2-447c-a745-cfa81d3e8632/img1.daumcdn.jpg)

가상 돔의 비교 과정에서는 **diffing 알고리즘**이 사용됩니다. 이 알고리즘은 두 가상 돔 트리를 효율적으로 비교하여 변경된 요소를 파악합니다.

### diffing 알고리즘 동작 방식

1. 이전 가상 돔 트리와 새로운 가상 돔 트리를 루트 노드부터 비교합니다.
2. **노드 유형이 다르면** 새 노드를 생성하여 기존 노드를 대체합니다.
3. **노드 유형이 같다면** 속성을 비교하여 변경된 속성만 업데이트합니다.
4. 이 과정을 **재귀적**으로 수행하여 모든 자식 노드를 비교합니다.

이 과정을 **재조정(Reconciliation)**이라고 부릅니다. 재조정을 통해 파악된 변경 사항만 실제 DOM에 반영하여 업데이트합니다.

# 리액트의 Batch Update 메커니즘

리액트는 여러 상태 업데이트를 한 번에 수행하는 **Batch Update 메커니즘**을 통해 더욱 효율적인 렌더링을 실현합니다. 이렇게 가상 돔은 실제 DOM을 직접 조작하지 않고 **간접적으로** 조작하면서 렌더링 성능을 크게 향상시킵니다.

![img1.daumcdn.png](https://prod-files-secure.s3.us-west-2.amazonaws.com/ea3c44fc-844e-4187-a085-e5e611ee52c2/4c3aaf81-fa2d-4d1a-8e3a-326a6e83560d/img1.daumcdn.png)

---

## **클래스형 컴포넌트의 라이프 사이클의 3가지 단계**

1. 생성 (Mounting)
2. 업데이트 (Updating)
3. 제거 (Unmounting)

---

## 1. 생성 (Mounting)

컴포넌트가 DOM에 추가되기 전과 후의 과정을 포함합니다.

### **1) constructor()**

- **역할:** 컴포넌트를 초기화하고 state와 props를 설정합니다.

```jsx
constructor(props) {
  super(props);
  this.state = { counter: 0 };
}
```

### **2) getDerivedStateFromProps(props, state)**

- **역할:** props로 받아온 값을 state로 설정합니다.
- **특징:** 최초 마운트와 이후 갱신 시 render 전에 호출됩니다.

```jsx
static getDerivedStateFromProps(props, state) {
  return { value: props.value };

```

### **3) render()**

- **역할:** UI를 렌더링합니다.
- **특징:** 클래스형 컴포넌트에서 필수 메서드.

### **4) componentDidMount()**

- **역할:** 컴포넌트가 처음 DOM에 렌더링된 직후 호출됩니다.
- **사용 사례:** API 호출, 외부 라이브러리 초기화 등.

```jsx
componentDidMount() {
  fetchData();
}
```

---

## **2. 업데이트 (Updating)**

컴포넌트의 props나 state가 변경될 때 실행됩니다.

### **1) shouldComponentUpdate(nextProps, nextState)**

- **역할:** 컴포넌트를 리렌더링할지 결정합니다.
- **특징:** true/false를 반환하며, 성능 최적화에 사용됩니다.

```jsx
shouldComponentUpdate(nextProps, nextState) {
  return nextProps.value !== this.props.value;
```

### **2) getSnapshotBeforeUpdate(prevProps, prevState)**

- **역할:** DOM 업데이트 직전의 상태를 캡처합니다.
- **사용 사례:** 스크롤 위치 저장 등.

### **3) componentDidUpdate(prevProps, prevState, snapshot)**

- **역할:** 업데이트가 DOM에 반영된 직후 호출됩니다.
- **주의:** 첫 렌더링과는 관련이 없습니다.

```jsx
componentDidUpdate(prevProps) {
  if (prevProps.value !== this.props.value) {
    console.log("Value updated");
  }
}
```

---

## **3. 제거 (Unmounting)**

컴포넌트가 DOM에서 제거될 때 호출됩니다.

### **componentWillUnmount()**

- **역할:** 정리 작업을 수행합니다.
- **사용 사례:** 구독 해제, 타이머 종료 등.

```jsx
componentWillUnmount() {
  clearTimeout(this.timer);
}
```

## **React Lifecycle Summary**

| **단계** | **메서드** | **설명** |
| --- | --- | --- |
| **Mounting** | `constructor()` | 컴포넌트 초기화. |
|  | `getDerivedStateFromProps(props, state)` | props로부터 state를 업데이트. |
|  | `render()` | UI 렌더링. |
|  | `componentDidMount()` | DOM 업데이트 후 초기화 작업 수행. |
| **Updating** | `getDerivedStateFromProps(props, state)` | props 변화에 따른 state 업데이트. |
|  | `shouldComponentUpdate(nextProps, nextState)` | 리렌더링 여부 결정. |
|  | `render()` | UI 업데이트. |
|  | `getSnapshotBeforeUpdate(prevProps, prevState)` | 업데이트 전 DOM 상태 캡처. |
|  | `componentDidUpdate(prevProps, prevState, snapshot)` | DOM 업데이트 후 작업 수행. |
| **Unmounting** | `componentWillUnmount()` | 정리 작업 수행. |
| **Error Handling** | `getDerivedStateFromError(error)` | 에러 발생 시 state 업데이트. |
|  | `componentDidCatch(error, info)` | 에러 로깅 및 추가 작업 수행. |

---

## **Function Component와 Hooks**

**함수형 컴포넌트에서는 React Hooks를 사용하여 라이프사이클을 대체합니다.**

- **`useEffect`**
    - **`componentDidMount`, `componentDidUpdate`, `componentWillUnmount`의 역할을 하나로 합침.**
    - **의존성 배열을 통해 특정 조건에서만 실행 가능.**
- **`useState`**
    - **클래스 컴포넌트의 state 대체.**