## JavaScript와 웹 브라우저

> 크롬 웹 브라우저는 V8엔진이 탑제된 자바스크립트 런타임이다.
> 

### JavaScript 런타임이란?

- 런타임이란, 프로그래밍 언어가 구동되는 환경을 말한다.
- JavaScript 런타임이란 JavaScript가 구동되는 환경을 말한다.
- 이러한 JavaScript 런타임의 종류로는 웹 브라우저(크롬, 파이어폭스 등)프로그램과 NodeJS라는 프로그램이 있다.
- 이러한 프로그램들에서 JavaScript가 구동되기 때문에 JavaScript 런타임이라고 한다.

### V8엔진이란?

- V8은 오픈 소스 JavaScript엔진중 하나이다.
- JavaScript와 **웹어셈블리(WebAssenbly)** 엔진이다.
- 크롬 웹 브라우저와 NodeJs에서 사용되고 있다.
- V8은 JavaScript를 바이트코드로 컴파일하고 실행하는 방식을 사용한다.

> *웹어셈블리란?
> 
> - C나 C++와 같은 프로그래밍 언어를 컴파일해서 어느 브라우저에서나 빠르게 실행되는 형식으로 바꿔주는 기술을 뜻한다.
> - 보통 웹 애플리케이션 개발시에는 JavaScript 프로그래밍 언어를 사용해 동적인 부분을 개발하는데 C나 C++언어들에 비해서는 느리다.
> - 게임이나 동영상 편집 등과 같은 고성능 웹 애플리케이션을 개발할 때 브라우저의 동작을 빠르게 하기위해서 C나 C++과 같은 언어로 개발할 수 있게 하는 것이다.
> - 고성능 웹 애플리케이션 개발 시 JavaScript와 같이 사용되고 JavaScript를 대체하는 것이 아닌 보완하는 기술인 것이다.

### V8 엔진의 구성

- JavaScript V8엔진 소스안에는 하나의 힙과 하나의 콜 스택만이 있다.
- setTimeout, DOM, AJAX 등과 같은 비동기 메소드가 없다.

### JavaScript 런타임 웹 브라우저의 Web APIs

- setTimeout, DOM, AJAX 등과 같은 비동기 메소드가 있다.
- 이벤트 루프와 콜백 큐를 가지고 있다.

---

# JavaScript와 비동기

## JavaScript와 싱글 스레드

JavaScript는 싱글 스레드 프로그래밍 언어이다.

[싱글 스레드와 멀티 스레드](https://velog.io/@ahsy92/%EA%B8%B0%EC%88%A0%EB%A9%B4%EC%A0%91-%EC%8B%B1%EA%B8%80%EC%8A%A4%EB%A0%88%EB%93%9C%EC%99%80-%EB%A9%80%ED%8B%B0%EC%8A%A4%EB%A0%88%EB%93%9C)

- JavaScript는 전통적인 단일 스레드이다.
- 코어가 여러개 있어도 메인 스레드라고 하는 단일 스레드에서만 작업을 수행할 수 있다.
- 이러한 싱글 스레드는 하나의 힙 영역과 하나의 콜 스택을 가진다.하나의 콜 스택을 가진다는 의미는 한 번에 한 가지 일 밖에 못한다는 의미이다.
- 아래의 예시처럼 싱글 스레드는 일을 동기적으로 처리한다.

```
function SignThreadTest() {
  console.log(1);
  for( let i=0; i<10000; i++ ) {
    console.log('자바스크립트는 싱글 스레드 프로그래밍 언어이다.');
  }
  console.log(2);
}
// '자바스크립트는 싱글 스레드 프로그래밍 언어이다.'가 10,000번 실행이 완료 될 때까지
// 콘솔 창에 '3' 이 찍히는 것을 기다려야한다.
SignThreadTest();
```

> 힙과 콜 스택
> 
> - JavaScript V8엔진에는 두 가지 주요 구성 요소가 있다.
> - 힙은 변수와 객체의 메모리할당에 사용되는 비정형 메모리이다.
> - 콜 스택은 코드를 읽고 함수가 실행된는 순서를 기억하고 있다.
> - 함수를 실행하려면 스택의 가장 위에 해당 함수를 넣게 되고 함수에서 리턴이 일어나면 스택의 가장 위쪽으로 함수를 꺼낸다.
> - V8 엔진에서 오류가 발생하면 스택 추적을 콘솔에 인쇄한다.[콜 스택 / 메모리 힙 구조](https://velog.io/@ahsy92/%EA%B8%B0%EC%88%A0%EB%A9%B4%EC%A0%91-%EC%BD%9C-%EC%8A%A4%ED%83%9D%EB%A9%94%EB%AA%A8%EB%A6%AC-%ED%9E%99-%EA%B5%AC%EC%A1%B0-%EB%8D%B0%EC%9D%B4%ED%84%B0-%EC%A0%80%EC%9E%A5-%EC%B0%B8%EC%A1%B0-%EC%9B%90%EB%A6%AC)

---

## JavaScript 동기와 블로킹

### 동기와 비동기

- 동기와 방식은 서버에서 요청을 보냈을 때 응답이 돌아와야 다음 동작을 수행할 수 있다. 즉, A작업이 모두 진행 될 때까지 B작은 대기해야하는 것이다.
- 비동기 방식은 반대로 요청을 보냈을 때 응답 상태와 상관없이 다음 동작을 수행할 수 있다. 즉, A작업을 시작하면서 동시에 B작업이 실행되는 것이다. A작업은 결과값이 나오는대로 출력되게 된다.

### 싱글 스레드는 블로킹을 만든다.

- 싱글 스레드는 동기적으로 처리되기 때문에 블로킹을 만든다.
- 동기적으로 AJAX 요청을 보내면 브라우저는 모든 응답이 완료될 때까지 멈춰있다.
- 동기적으로 실행되는 네트워크 요청이 콜 스택을 블로킹하여 브라우저는 다른 일을 할 수 없다. 여기서 주의할 점은 "동기적으로 네트워크 요청을 보내면" 그렇다는 것이지 웹 브라우저가 제공하는 API가 동기적으로 요청을 보낸다는 것이 아니다.

> 💡 블로킹이란?
> 
> - 느리게 동작되는 코드. 느린 동작이 스택에 남아있는 것을 블로킹이라고 한다.
> - 웹 브라우저에서 코드가 실행되는데 코드가 종료될 때까지 유저가 클릭을 해도 어떠한 반응을 하지 않는 상태가 된다.
> - Call Stack이 멈춘 상태, 이 상태를 블로킹 상태라고 한다.

---

## JavaScript 비동기와 논 블로킹

동기적 처리의 문제점 때문에 브라우저는 AJAX 요청을 비동기적으로 실행한다.

### 웹 브라우저의 Web APIs는 비동기로 처리한다.

- 앞에서 웹 브라우저네 Web APIs에는 setTimeout, DOM, AJAX 요청이 있고, 이벤트 루프와 콜백 큐를 가지고 있다고 했다.
- JavaScript 자체는 비동기적으로 요청을 처리할 수 없다. JavaScript 런타임 안에 지원하는 API로 비동기 요청을 처리할 수 있게 하는 것이다.

### 비동기 콜백으로 싱글 스레드 프로그래밍 언어에서 블로킹을 해결할 수 있다.

- 웹 브라우저와 NodeJs에는 동기로 처리하는 블로킹 메소드가 거의 없다.
- 대부분 지원 메소드가 비동기 처리를 하게끔 만들어졋다.
- 그렇다면 웹 브라우저와 NodeJs에서 요청을 비동기로 어떻게 처리할 수 있는 것일까?
- 이는 어떤 코드를 실행하면 결국 콜백을 받고 이걸 나중에 실행한다는 말이다.
- 자세하게 이야기하면 함수 호출 시 당장 실행하는 것이 아니라(동기→블로킹), **일단 어느 곳에 쌓아두고 동시에 요청을 처리**하고(비동기→논 블로킹) 요청이 완료된 순서대로 처리(스택 이용)한다는 말이다.

---

# Event Loop

# **1. 이벤트 루프의 존재 이유**

### JavaScript는 싱글 스레드 기반의 언어

- 스레드는 **프로세스의 실행 단위**

### 블로킹

- 스레드의 긴 작업이 완료될 때까지 다른 모든 작업들이 멈춰있다가 해당 작업이 끝난 후에 다시 진행

### 논블로킹

- 웹에서 파일도 다운로드하면서 웹 서핑도 하고 동영상도 보고 여러 가지 일을 할 수 있습니다.

### 이벤트 루프의 중요성

- 논블로킹 방식에서 필요한 것처럼, 이벤트 루프는 긴 작업을 하고 있는 동안 짧은 작업들도 같이 처리할 수 있음
- 즉, 이벤트 루프는 우리의 작은 스레드에게 어떤 작업부터 시작하고 언제 다음 작업으로 넘어갈지 알려주는 역할을 함

# **2. 이벤트 루프의 구조**

![1_4lHHyfEhVB0LnQ3HlhSs8g.png](https://www.notion.so/image/https%3A%2F%2Fprod-files-secure.s3.us-west-2.amazonaws.com%2Fea3c44fc-844e-4187-a085-e5e611ee52c2%2Fc76798d8-7336-4562-ae75-2dc6ad07c450%2F1_4lHHyfEhVB0LnQ3HlhSs8g.png?table=block&id=f88b35fd-a5e5-42fb-8c56-090f0b2b8092&spaceId=ea3c44fc-844e-4187-a085-e5e611ee52c2&width=2000&userId=622e8ac6-8100-4f16-b6f6-956af1935309&cache=v2)

## 자바스크립트 엔진

- **메모리 힙(Memory Heap)**: 메모리 힙은 컴퓨터가 정보를 저장하는 곳입니다. 즉, 자바스크립트 관점에서 보면 우리가 만드는 객체, 배열, 함수 등의 데이터가 저장되는 공간입니다.
- **콜 스택(Call Stack)**: 콜 스택은 자바스크립트 관점에서 봤을 때 자바스크립트의 할 일 목록이라고 생각하면 됩니다. 함수를 호출하게 되면 해당 함수의 정보가 콜 스택에 쌓이게 되고, 먼저 들어간 것이 마지막에 나오는 **FILO**(First In Last Out) 구조입니다.

## 자바스크립트 엔진 외부

- 주로 브라우저(크롬, 파이어폭스, 사파리 등)나 Node.js와 같은 자바스크립트 런타임 환경에서 제공

- **웹 API(Web APIs)** : 웹 API는 브라우저가 제공하는 다양한 기능들을 의미합니다. 예를 들어, HTTP 요청, setTimeout 등의 기능들이 포함됩니다. 이런 작업들은 주로 비동기적으로 처리가 되므로 완료 시점을 정확히 알 수 없습니다.

- **콜백 큐(Callback Queue)**: 콜백 큐는 비동기 작업(예: setTimeout, HTTP 요청)의 결과나  실행되어야 하는 작업들이 대기하는 공간입니다. 먼저 들어간 작업이 먼저 나가는 **FIFO**(First In First Out) 구조입니다. 여기에 있는 콜백 함수들은 콜스택이 비어졌을 때 먼저 대기열에 들어온 순서대로 수행됩니다.
    - **태스크 큐(Task Queue)**: 일반적으로 매크로 태스크(Macrotask Queue)라고도 부릅니다. setTimeout, setInterval 등의 비동기 작업이 이곳에 들어가게 됩니다.
    - **마이크로태스크 큐(Microtask Queue)**: 프로미스(Promise)의 콜백 함수나 async / await과 같은 코드가 이곳에 들어갑니다.
    - **애니메이션 프레임(Animation Frames)**: 브라우저 환경에서 화면을 업데이트하는 작업도 비동기적으로 처리됩니다. requestAnimationFrames과 같은 코드가 여기에 해당됩니다.
    
    ```
    💡 TIP
    마이크로태스크 큐(Microtask Queue) > 애니메이션 프레임(Animation Frames) > 태스크 큐(Task Queue) 순으로  Microtask Queue가 가장 먼저 실행되고 Task Queue가 가장 늦게 실행되는 우선순위를 가지고 있습니다.
    ```
    

# 3. 이벤트 루프의 동작과정

![img.gif](https://file.notion.so/f/f/ea3c44fc-844e-4187-a085-e5e611ee52c2/da25304f-0244-4a1b-9bec-d285389cc0e4/img.gif?table=block&id=0bf2f93e-e97d-4439-b5f8-0c4e9abc4d23&spaceId=ea3c44fc-844e-4187-a085-e5e611ee52c2&expirationTimestamp=1736812800000&signature=xefxSwlwWoj_w6FHNTeFuWeFKp15zrWq6EYcgIMPoLI)

- **콜 스택(Call Stack) 확인:** 이벤트 루프는 먼저 현재 콜 스택이 비어 있는지 확인합니다. 만약 콜 스택에 아직 처리되지 않은 함수가 있다면, 해당 함수가 완전히 실행될 때까지 기다립니다.
- **콜백 큐(Callback Queue) 확인:** 만약 콜 스택이 비어 있다면, 이제 콜백 큐를 확인합니다. 콜백 큐에는 웹 API 등에서 생성된 콜백 함수들이 대기합니다.
- **함수 이동**: 콜백 큐에서 가장 오래된 함수를 꺼내서 콜 스택으로 옮깁니다.
- **함수 실행**: 이제 해당 함수가 콜 스택에서 실행되고 실행이 끝나면 콜 스택에서 빠져나가게 됩니다.
- 위 과정들을 프로그램이 종료될 때까지 반복합니다.

## 예시

```
function greet() {
  return 'Hello!';
}

function respond() {
  return setTimeout(() => {
    return 'Hey!';
  }, 1000);
}

greet();
respond();
```

![img.gif](https://file.notion.so/f/f/ea3c44fc-844e-4187-a085-e5e611ee52c2/e1793a60-76ff-408f-bb39-210ace54dfcc/img.gif?table=block&id=07a802b0-6a19-4227-a095-eed072ba3677&spaceId=ea3c44fc-844e-4187-a085-e5e611ee52c2&expirationTimestamp=1736812800000&signature=EB9Tp8M0dguFXsTnHT7doVu1_WYSUPQfCz78-xhbO4c)

1. great() 함수 호출
2. 콜 스택에 great() 함수 넣음
3. 바로 실행되어 “Hello”를 출력하고 콜 스택에서 사라짐
4. respond() 함수 호출
5. respond 함수는  Web API가 제공하는 setTimeout 함수를 반환하기 때문에 메인 스레드를 차단하지 않고 작업을 지연
6. 따라서 setTimeout과 같은 비동기 함수들은 호출되면 웹 API로 전달

![img.gif](https://file.notion.so/f/f/ea3c44fc-844e-4187-a085-e5e611ee52c2/4ddf3277-b207-4b46-a8cd-47f8f3053ce3/img.gif?table=block&id=8b31d475-f971-4bbe-b114-4f46a041e596&spaceId=ea3c44fc-844e-4187-a085-e5e611ee52c2&expirationTimestamp=1736812800000&signature=ZfPlpjfvxc1H6410UlkNMX8y7rRA6HUjvtH-7JwdUzg)

1. setTimeout()과 respond()는 콜 스택에서 빠져나오면서 값을 반환하게 되고 setTimeout에 전달한 콜백 함수는 따로 빠져나와 웹 API로 이동
2. 웹 API에서 setTimeout 함수의 두 번째 인수였던 1000ms(1초)만큼 실행

![img.gif](https://file.notion.so/f/f/ea3c44fc-844e-4187-a085-e5e611ee52c2/f4c2541f-f9f5-45db-9fe2-9737a6a1e9b4/img.gif?table=block&id=e31435c1-2b7d-4c7e-92b1-a5ddb6ead61a&spaceId=ea3c44fc-844e-4187-a085-e5e611ee52c2&expirationTimestamp=1736812800000&signature=cIqXbO4ANqNjcm3EQJUcmc3KWQ3DCYcA0h4jx3x7x0s)

1. 1000ms동안 실행이 끝난 후 바로 콜 스택으로 들어가는 것이 아닌 콜백 큐로 들어가게 됩니다. 
자세하게는 태스크 큐(Task Queue)로 들어간 것

![img.gif](https://file.notion.so/f/f/ea3c44fc-844e-4187-a085-e5e611ee52c2/2e6929ce-3564-4b6d-a4c2-1507b588cca0/img.gif?table=block&id=fb42e0c4-e52a-480a-aac7-191531da5ae7&spaceId=ea3c44fc-844e-4187-a085-e5e611ee52c2&expirationTimestamp=1736812800000&signature=Tbn1TMMsqVLRDyLojYlOphbTibXucpzxGDZgFzbfsu8)

1. 이제 이벤트 루프가 콜 스택이 비어있는지 확인 후, 콜백 큐에 있는 콜백 함수를 콜 스택에 추가

![img.gif](https://file.notion.so/f/f/ea3c44fc-844e-4187-a085-e5e611ee52c2/9f019082-a5f8-4871-944a-113bd9d9d7b3/img.gif?table=block&id=32688c21-c627-4971-b4da-3f4cc64f8d06&spaceId=ea3c44fc-844e-4187-a085-e5e611ee52c2&expirationTimestamp=1736812800000&signature=-KsM-4zMDDQdj9KdxQ7mzzeait16TJ_TKDB3hs0k8JI)

1. 콜백 함수는 콜 스택에 추가되고, 호출되고, 값을 반환한 뒤에 콜 스택에서 빠져나가게 됩니다.