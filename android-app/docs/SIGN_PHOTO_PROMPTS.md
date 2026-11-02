# 새 간판 36장 실사 이미지 생성 프롬프트

코드로 그린 일러스트를 실사 사진으로 바꾸기 위한 프롬프트입니다. ChatGPT 등 이미지 생성 도구에 하나씩 넣어 생성하세요.

## 공통 규칙 (모든 프롬프트에 포함됨)
- 가로 4:3, 실제 한국 거리 사진 같은 자연광 실사
- 간판의 한글이 **정확히** 보여야 함 (오탈자가 있으면 다시 생성)
- 영어·일본어·중국어 글자 없음, 실제 상호·전화번호·로고·워터마크 없음, 얼굴 식별 불가

## 교체 방법
1. 생성한 이미지를 한 폴더에 `<카드 ID>.png` 또는 `.jpg` 이름으로 저장 (예: `bank.png`)
2. PowerShell: `android-app\tools\import-sign-photos.ps1 -InputDirectory <폴더>` → 960×720 JPEG로 `assets/generated/travel/`에 교체
3. `tools/reviewed-copy.mjs`의 `contentVersion`을 1 올리고 `node tools/export-content.mjs`, `node --test tools/verify-content.test.mjs` 실행 후 빌드

## 카드별 프롬프트

### guesthouse — 게스트하우스 (Guesthouse, STAY)
```
Photorealistic travel photo, 4:3 landscape, natural daylight, shot in South Korea: a Korean street-level shopfront with a large illuminated signboard above the entrance. The sign shows only the Korean text "게스트하우스" in clear, correctly spelled Hangul, large and fully visible. No English or other languages, no real brand names, no phone numbers, no logos, no watermark, no identifiable faces. Realistic materials, slight depth of field, the whole sign in frame.
```

### front-desk — 프런트 (Front desk, STAY)
```
Photorealistic travel photo, 4:3 landscape, natural daylight, shot in South Korea: an indoor hotel lobby wall with a metal sign plate above the reception counter. The sign shows only the Korean text "프런트" in clear, correctly spelled Hangul, large and fully visible. No English or other languages, no real brand names, no phone numbers, no logos, no watermark, no identifiable faces. Realistic materials, slight depth of field, the whole sign in frame.
```

### museum — 박물관 (Museum, STAY)
```
Photorealistic travel photo, 4:3 landscape, natural daylight, shot in South Korea: a brown Korean tourist direction sign on a pole along a city sidewalk. The sign shows only the Korean text "박물관" in clear, correctly spelled Hangul, large and fully visible. No English or other languages, no real brand names, no phone numbers, no logos, no watermark, no identifiable faces. Realistic materials, slight depth of field, the whole sign in frame.
```

### bank — 은행 (Bank, DAILY)
```
Photorealistic travel photo, 4:3 landscape, natural daylight, shot in South Korea: a Korean street-level shopfront with a large illuminated signboard above the entrance. The sign shows only the Korean text "은행" in clear, correctly spelled Hangul, large and fully visible. No English or other languages, no real brand names, no phone numbers, no logos, no watermark, no identifiable faces. Realistic materials, slight depth of field, the whole sign in frame.
```

### currency-exchange — 환전소 (Currency exchange, DAILY)
```
Photorealistic travel photo, 4:3 landscape, natural daylight, shot in South Korea: a Korean street-level shopfront with a large illuminated signboard above the entrance. The sign shows only the Korean text "환전소" in clear, correctly spelled Hangul, large and fully visible. No English or other languages, no real brand names, no phone numbers, no logos, no watermark, no identifiable faces. Realistic materials, slight depth of field, the whole sign in frame.
```

### post-office — 우체국 (Post office, DAILY)
```
Photorealistic travel photo, 4:3 landscape, natural daylight, shot in South Korea: a Korean street-level shopfront with a large illuminated signboard above the entrance. The sign shows only the Korean text "우체국" in clear, correctly spelled Hangul, large and fully visible. No English or other languages, no real brand names, no phone numbers, no logos, no watermark, no identifiable faces. Realistic materials, slight depth of field, the whole sign in frame.
```

### supermarket — 마트 (Supermarket, DAILY)
```
Photorealistic travel photo, 4:3 landscape, natural daylight, shot in South Korea: a Korean street-level shopfront with a large illuminated signboard above the entrance. The sign shows only the Korean text "마트" in clear, correctly spelled Hangul, large and fully visible. No English or other languages, no real brand names, no phone numbers, no logos, no watermark, no identifiable faces. Realistic materials, slight depth of field, the whole sign in frame.
```

### laundromat — 빨래방 (Laundromat, DAILY)
```
Photorealistic travel photo, 4:3 landscape, natural daylight, shot in South Korea: a Korean street-level shopfront with a large illuminated signboard above the entrance. The sign shows only the Korean text "빨래방" in clear, correctly spelled Hangul, large and fully visible. No English or other languages, no real brand names, no phone numbers, no logos, no watermark, no identifiable faces. Realistic materials, slight depth of field, the whole sign in frame.
```

### hair-salon — 미용실 (Hair salon, DAILY)
```
Photorealistic travel photo, 4:3 landscape, natural daylight, shot in South Korea: a Korean street-level shopfront with a large illuminated signboard above the entrance. The sign shows only the Korean text "미용실" in clear, correctly spelled Hangul, large and fully visible. No English or other languages, no real brand names, no phone numbers, no logos, no watermark, no identifiable faces. Realistic materials, slight depth of field, the whole sign in frame.
```

### bakery — 빵집 (Bakery, DAILY)
```
Photorealistic travel photo, 4:3 landscape, natural daylight, shot in South Korea: a Korean street-level shopfront with a large illuminated signboard above the entrance. The sign shows only the Korean text "빵집" in clear, correctly spelled Hangul, large and fully visible. No English or other languages, no real brand names, no phone numbers, no logos, no watermark, no identifiable faces. Realistic materials, slight depth of field, the whole sign in frame.
```

### bookstore — 서점 (Bookstore, DAILY)
```
Photorealistic travel photo, 4:3 landscape, natural daylight, shot in South Korea: a Korean street-level shopfront with a large illuminated signboard above the entrance. The sign shows only the Korean text "서점" in clear, correctly spelled Hangul, large and fully visible. No English or other languages, no real brand names, no phone numbers, no logos, no watermark, no identifiable faces. Realistic materials, slight depth of field, the whole sign in frame.
```

### hospital — 병원 (Hospital / clinic, DAILY)
```
Photorealistic travel photo, 4:3 landscape, natural daylight, shot in South Korea: a Korean street-level shopfront with a large illuminated signboard above the entrance. The sign shows only the Korean text "병원" in clear, correctly spelled Hangul, large and fully visible. No English or other languages, no real brand names, no phone numbers, no logos, no watermark, no identifiable faces. Realistic materials, slight depth of field, the whole sign in frame.
```

### dental-clinic — 치과 (Dental clinic, DAILY)
```
Photorealistic travel photo, 4:3 landscape, natural daylight, shot in South Korea: a Korean street-level shopfront with a large illuminated signboard above the entrance. The sign shows only the Korean text "치과" in clear, correctly spelled Hangul, large and fully visible. No English or other languages, no real brand names, no phone numbers, no logos, no watermark, no identifiable faces. Realistic materials, slight depth of field, the whole sign in frame.
```

### phone-store — 휴대폰 (Mobile phone shop, DAILY)
```
Photorealistic travel photo, 4:3 landscape, natural daylight, shot in South Korea: a Korean street-level shopfront with a large illuminated signboard above the entrance. The sign shows only the Korean text "휴대폰" in clear, correctly spelled Hangul, large and fully visible. No English or other languages, no real brand names, no phone numbers, no logos, no watermark, no identifiable faces. Realistic materials, slight depth of field, the whole sign in frame.
```

### duty-free — 면세점 (Duty-free shop, DAILY)
```
Photorealistic travel photo, 4:3 landscape, natural daylight, shot in South Korea: a Korean street-level shopfront with a large illuminated signboard above the entrance. The sign shows only the Korean text "면세점" in clear, correctly spelled Hangul, large and fully visible. No English or other languages, no real brand names, no phone numbers, no logos, no watermark, no identifiable faces. Realistic materials, slight depth of field, the whole sign in frame.
```

### sale — 세일 (Sale, DAILY)
```
Photorealistic travel photo, 4:3 landscape, natural daylight, shot in South Korea: a Korean shop window with a big red promotional banner. The sign shows only the Korean text "세일" in clear, correctly spelled Hangul, large and fully visible. No English or other languages, no real brand names, no phone numbers, no logos, no watermark, no identifiable faces. Realistic materials, slight depth of field, the whole sign in frame.
```

### closed-today — 휴무 (Closed (day off), DAILY)
```
Photorealistic travel photo, 4:3 landscape, natural daylight, shot in South Korea: a glass shop door with a small hanging sign. The sign shows only the Korean text "휴무" in clear, correctly spelled Hangul, large and fully visible. No English or other languages, no real brand names, no phone numbers, no logos, no watermark, no identifiable faces. Realistic materials, slight depth of field, the whole sign in frame.
```

### no-smoking — 금연 (No smoking, SAFETY)
```
Photorealistic travel photo, 4:3 landscape, natural daylight, shot in South Korea: a white Korean prohibition sign with a red circle-and-slash pictogram mounted on a wall. The sign shows only the Korean text "금연" in clear, correctly spelled Hangul, large and fully visible. No English or other languages, no real brand names, no phone numbers, no logos, no watermark, no identifiable faces. Realistic materials, slight depth of field, the whole sign in frame.
```

### no-entry — 출입금지 (No entry, SAFETY)
```
Photorealistic travel photo, 4:3 landscape, natural daylight, shot in South Korea: a white Korean prohibition sign with a red circle-and-slash pictogram mounted on a wall. The sign shows only the Korean text "출입금지" in clear, correctly spelled Hangul, large and fully visible. No English or other languages, no real brand names, no phone numbers, no logos, no watermark, no identifiable faces. Realistic materials, slight depth of field, the whole sign in frame.
```

### caution — 주의 (Caution, SAFETY)
```
Photorealistic travel photo, 4:3 landscape, natural daylight, shot in South Korea: a yellow Korean warning sign with a black triangle pictogram mounted on a wall. The sign shows only the Korean text "주의" in clear, correctly spelled Hangul, large and fully visible. No English or other languages, no real brand names, no phone numbers, no logos, no watermark, no identifiable faces. Realistic materials, slight depth of field, the whole sign in frame.
```

### danger — 위험 (Danger, SAFETY)
```
Photorealistic travel photo, 4:3 landscape, natural daylight, shot in South Korea: a Korean danger sign with a red header on an industrial wall. The sign shows only the Korean text "위험" in clear, correctly spelled Hangul, large and fully visible. No English or other languages, no real brand names, no phone numbers, no logos, no watermark, no identifiable faces. Realistic materials, slight depth of field, the whole sign in frame.
```

### fire-extinguisher — 소화기 (Fire extinguisher, SAFETY)
```
Photorealistic travel photo, 4:3 landscape, natural daylight, shot in South Korea: a red Korean fire-equipment sign above a fire extinguisher in a building corridor. The sign shows only the Korean text "소화기" in clear, correctly spelled Hangul, large and fully visible. No English or other languages, no real brand names, no phone numbers, no logos, no watermark, no identifiable faces. Realistic materials, slight depth of field, the whole sign in frame.
```

### evacuation-shelter — 대피소 (Evacuation shelter, SAFETY)
```
Photorealistic travel photo, 4:3 landscape, natural daylight, shot in South Korea: a green Korean safety information sign in a subway station or building corridor. The sign shows only the Korean text "대피소" in clear, correctly spelled Hangul, large and fully visible. No English or other languages, no real brand names, no phone numbers, no logos, no watermark, no identifiable faces. Realistic materials, slight depth of field, the whole sign in frame.
```

### slippery — 미끄럼 주의 (Caution: slippery, SAFETY)
```
Photorealistic travel photo, 4:3 landscape, natural daylight, shot in South Korea: a yellow Korean warning sign with a black triangle pictogram mounted on a wall. The sign shows only the Korean text "미끄럼 주의" in clear, correctly spelled Hangul, large and fully visible. No English or other languages, no real brand names, no phone numbers, no logos, no watermark, no identifiable faces. Realistic materials, slight depth of field, the whole sign in frame.
```

### watch-your-step — 발밑 주의 (Watch your step, SAFETY)
```
Photorealistic travel photo, 4:3 landscape, natural daylight, shot in South Korea: a yellow-and-black floor sticker at the edge of steps in a Korean station. The sign shows only the Korean text "발밑 주의" in clear, correctly spelled Hangul, large and fully visible. No English or other languages, no real brand names, no phone numbers, no logos, no watermark, no identifiable faces. Realistic materials, slight depth of field, the whole sign in frame.
```

### no-photos — 촬영금지 (No photography, SAFETY)
```
Photorealistic travel photo, 4:3 landscape, natural daylight, shot in South Korea: a white Korean prohibition sign with a red circle-and-slash pictogram mounted on a wall. The sign shows only the Korean text "촬영금지" in clear, correctly spelled Hangul, large and fully visible. No English or other languages, no real brand names, no phone numbers, no logos, no watermark, no identifiable faces. Realistic materials, slight depth of field, the whole sign in frame.
```

### no-parking — 주차금지 (No parking, SAFETY)
```
Photorealistic travel photo, 4:3 landscape, natural daylight, shot in South Korea: a white Korean prohibition sign with a red circle-and-slash pictogram mounted on a wall. The sign shows only the Korean text "주차금지" in clear, correctly spelled Hangul, large and fully visible. No English or other languages, no real brand names, no phone numbers, no logos, no watermark, no identifiable faces. Realistic materials, slight depth of field, the whole sign in frame.
```

### aed — 자동심장충격기 (AED (defibrillator), SAFETY)
```
Photorealistic travel photo, 4:3 landscape, natural daylight, shot in South Korea: a green Korean safety information sign in a subway station or building corridor. The sign shows only the Korean text "자동심장충격기" in clear, correctly spelled Hangul, large and fully visible. No English or other languages, no real brand names, no phone numbers, no logos, no watermark, no identifiable faces. Realistic materials, slight depth of field, the whole sign in frame.
```

### police-box — 파출소 (Police box, SAFETY)
```
Photorealistic travel photo, 4:3 landscape, natural daylight, shot in South Korea: a Korean street-level shopfront with a large illuminated signboard above the entrance. The sign shows only the Korean text "파출소" in clear, correctly spelled Hangul, large and fully visible. No English or other languages, no real brand names, no phone numbers, no logos, no watermark, no identifiable faces. Realistic materials, slight depth of field, the whole sign in frame.
```

### school-zone — 어린이 보호구역 (Children’s protection zone, SAFETY)
```
Photorealistic travel photo, 4:3 landscape, natural daylight, shot in South Korea: a Korean roadside traffic sign on a pole next to a road. The sign shows only the Korean text "어린이 보호구역" in clear, correctly spelled Hangul, large and fully visible. No English or other languages, no real brand names, no phone numbers, no logos, no watermark, no identifiable faces. Realistic materials, slight depth of field, the whole sign in frame.
```

### crosswalk — 횡단보도 (Pedestrian crossing, SAFETY)
```
Photorealistic travel photo, 4:3 landscape, natural daylight, shot in South Korea: a Korean roadside traffic sign on a pole next to a road. The sign shows only the Korean text "횡단보도" in clear, correctly spelled Hangul, large and fully visible. No English or other languages, no real brand names, no phone numbers, no logos, no watermark, no identifiable faces. Realistic materials, slight depth of field, the whole sign in frame.
```

### no-swimming — 수영금지 (No swimming, SAFETY)
```
Photorealistic travel photo, 4:3 landscape, natural daylight, shot in South Korea: a white Korean prohibition sign with a red circle-and-slash pictogram mounted on a wall. The sign shows only the Korean text "수영금지" in clear, correctly spelled Hangul, large and fully visible. No English or other languages, no real brand names, no phone numbers, no logos, no watermark, no identifiable faces. Realistic materials, slight depth of field, the whole sign in frame.
```

### under-construction — 공사중 (Under construction, SAFETY)
```
Photorealistic travel photo, 4:3 landscape, natural daylight, shot in South Korea: a Korean construction-site barrier with a yellow sign. The sign shows only the Korean text "공사중" in clear, correctly spelled Hangul, large and fully visible. No English or other languages, no real brand names, no phone numbers, no logos, no watermark, no identifiable faces. Realistic materials, slight depth of field, the whole sign in frame.
```

### electric-shock — 감전주의 (Danger of electric shock, SAFETY)
```
Photorealistic travel photo, 4:3 landscape, natural daylight, shot in South Korea: a yellow Korean warning sign with a black triangle pictogram mounted on a wall. The sign shows only the Korean text "감전주의" in clear, correctly spelled Hangul, large and fully visible. No English or other languages, no real brand names, no phone numbers, no logos, no watermark, no identifiable faces. Realistic materials, slight depth of field, the whole sign in frame.
```

### push — 미세요 (Push, SAFETY)
```
Photorealistic travel photo, 4:3 landscape, natural daylight, shot in South Korea: a glass entrance door of a Korean building with a sticker on the glass. The sign shows only the Korean text "미세요" in clear, correctly spelled Hangul, large and fully visible. No English or other languages, no real brand names, no phone numbers, no logos, no watermark, no identifiable faces. Realistic materials, slight depth of field, the whole sign in frame.
```

### pull — 당기세요 (Pull, SAFETY)
```
Photorealistic travel photo, 4:3 landscape, natural daylight, shot in South Korea: a glass entrance door of a Korean building with a sticker on the glass. The sign shows only the Korean text "당기세요" in clear, correctly spelled Hangul, large and fully visible. No English or other languages, no real brand names, no phone numbers, no logos, no watermark, no identifiable faces. Realistic materials, slight depth of field, the whole sign in frame.
```

