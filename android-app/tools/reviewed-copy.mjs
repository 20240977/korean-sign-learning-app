// AI self-review requested by the user. This is not native-speaker or asset-rights approval.
export const contentReview = {
  status: 'SELF_REVIEWED', reviewer: 'AI assistant', reviewedOn: '2026-11-02',
  contentVersion: 10, cardCount: 100, translationCount: 400,
  scope: ['meaning', 'explanation', 'terminology', 'UI copy', 'placeholders', 'language labels'],
  limitations: ['No native-speaker review', 'No audio pronunciation listening review', 'No commercial asset-rights approval'],
};

// Only corrections are stored here. The original 192 translations were read and compared with Korean.
export const cardCorrections = {
  'jontong-market': { en: { explanation: 'A local market selling food and everyday goods.' } },
  emergency: { en: { explanation: 'Marks an exit intended for emergency evacuation.' } },
  'train-station': {
    en: { explanation: 'Marks a railway station. Check the train service and destination before boarding.' },
    ja: { explanation: '鉄道の駅を示します。乗車前に列車の種類と行き先を確認しましょう。' },
    'zh-Hans': { explanation: '表示火车站，乘车前请确认列车类型和目的地。' },
  },
  'taxi-stand': { en: { explanation: 'A designated place to queue for taxis at airports, stations, and busy areas.' } },
  'vacant-taxi': {
    en: { explanation: 'On a taxi, 빈차 means it is available for hire. Read the wording rather than relying only on the light color.' },
    ja: { explanation: 'タクシーの「빈차」は乗車できる空車を意味します。ランプの色だけでなく、表示の文字を確認しましょう。' },
    'zh-Hans': { explanation: '出租车上的“빈차”表示空车，可以乘坐。请查看文字，不要只根据灯光颜色判断。' },
  },
  'card-topup': { 'zh-Hans': { meaning: '交通卡充值' } },
  'tourist-info': { ja: { explanation: '道案内や地図、観光情報が必要なときに利用する窓口です。' } },
  donkatsu: { ja: { meaning: 'とんかつ', explanation: '衣をつけて揚げた豚肉に、ソース、ご飯、キャベツ、スープなどを添えて提供します。' } },
  gopchang: {
    ja: { meaning: 'コプチャン（腸の焼き物）', explanation: '牛や豚の腸を焼いて食べる料理です。野菜や締めの炒飯を提供する店もあります。' },
    'zh-Hans': { explanation: '通常供应烤牛肠或猪肠，有些店还会搭配蔬菜，并在最后制作炒饭。' },
  },
  naengmyeon: {
    en: { explanation: 'Chewy noodles served in cold broth or mixed with a spicy sauce. Noodle ingredients vary by style.' },
    ja: { explanation: '冷たいスープに入れたり、辛いタレで和えたりする、コシのある麺料理です。麺の原料は種類によって異なります。' },
    'zh-Hans': { explanation: '有嚼劲的面条，配冷汤或辣酱拌食。不同种类的冷面所用原料有所不同。' },
  },
  'gisa-sikdang': { ja: { explanation: '運転手に親しまれてきた、手頃な価格でボリュームのある定食を出す食堂です。一般の旅行者も利用できます。' } },
  'sundae-gukbap': { ja: { explanation: '韓国の血入りソーセージ「スンデ」と豚肉などが入った温かいスープに、ご飯を合わせた料理です。' } },
};

export const reviewedUiCopy = [
  ['Retry reset', 'リセットを再試行', '重试重置'],
  ['{n} signs available', '学習できる看板：{n}枚', '可学习的招牌：{n}个'],
  ['This set: {n} signs', '今回のセット：{n}枚', '本组：{n}个招牌'],
  ['Korean sign to recognize', '読み取り練習用の韓国の看板', '请辨认这个韩文招牌'],
  ['EN', 'EN', 'EN'], ['日本語', '日本語', '日本語'], ['中文', '中文', '中文'], ['한국어', '한국어', '한국어'],
  ['Left for “I know” · Right for “Not yet”', '左：知っている · 右：まだ', '向左：认识 · 向右：还不认识'],
  ['✕ You marked: Not yet', '✕「まだ」を選択しました', '✕ 你选择了：还不认识'],
  ['{n} travel signs', '旅行で見かける看板{n}枚', '{n}个旅行中常见的招牌'],
  ['Unavailable', '利用できません', '不可用'],
  ['Korean sign preview', '韓国の看板のプレビュー', '韩文招牌预览'],
  ['Loading image…', '画像を読み込んでいます…', '正在加载图片…'],
  ['Image unavailable. You can still study the sign text.', '画像を表示できません。看板の文字で学習を続けられます。', '图片无法显示，仍可通过招牌文字继续学习。'],
  ['Loading audio…', '音声を読み込んでいます…', '正在加载语音…'],
  ['Playing pronunciation', '発音を再生中', '正在播放发音'],
  ['Audio unavailable. Please retry pronunciation.', '音声を再生できません。もう一度お試しください。', '语音无法播放，请重试。'],
  ['Development preview · AI self-reviewed translations', '開発プレビュー・翻訳はAIによる自己検証済み', '开发预览 · 翻译已由AI自行校对'],
  ['Translations were AI self-reviewed. Commercial asset rights remain unverified. Not for distribution.',
    '翻訳はAIによる自己検証済みです。素材の商用利用権は未確認のため、配布用ではありません。',
    '翻译已由AI自行校对。素材商业使用权尚未确认，不可分发。'],
  ['App {version} · Content pack {pack}', 'アプリ {version}・教材バージョン {pack}', '应用 {version} · 内容包 {pack}'],
  ['100 signs · Offline pronunciation', '看板100枚・オフライン発音', '100个招牌 · 离线发音'],
  ["TODAY'S KOREA SET", '今日の韓国の看板', '今日韩国招牌'],
  ['You practiced {n} Korean signs.', '韓国の看板を{n}枚練習しました。', '你练习了{n}个韩国招牌。'],
  ['No accounts, ads or analytics transmission.', 'アカウント、広告、分析データの送信はありません。', '无需账号、无广告，不发送分析数据。'],
];
