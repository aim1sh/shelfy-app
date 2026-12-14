export type Pattern = 'frame' | 'stripes' | 'circle' | 'diamond' | 'arch' | 'band' | 'sun' | 'waves' | 'grid' | 'plain'

export type Book = {
  id: string
  title: string
  author: string
  year: number
  genre: string
  pages: number
  rating: number
  ratings: number
  publisher: string
  blurb: string
  description: string
  quotes: string[]
  cover: { bg: string; fg: string; accent: string; pattern: Pattern; serif?: 'display' | 'brand' }
}

export type Status = 'want' | 'reading' | 'read' | 'dnf'

export const STATUS_LABEL: Record<Status, string> = {
  want: 'Want to Read',
  reading: 'Currently Reading',
  read: 'Read',
  dnf: 'Did Not Finish',
}

export const GENRES = [
  'Fiction',
  'Mystery',
  'Romance',
  'Fantasy',
  'Classics',
  'Poetry',
  'Philosophy',
  'Horror',
  'History',
  'Science Fiction',
]

const P = '#f2e8d5'
const C = '#e6d8bd'

export const BOOKS: Book[] = [
  {
    id: 'remains',
    title: 'The Remains of the Day',
    author: 'Kazuo Ishiguro',
    year: 1989,
    genre: 'Fiction',
    pages: 245,
    rating: 4.2,
    ratings: 18342,
    publisher: 'Faber & Faber',
    blurb: 'An English butler motors through the West Country, and through a lifetime of quiet devotion.',
    description:
      'In the summer of 1956, Stevens, a long-serving butler at Darlington Hall, embarks on a motoring trip through the West Country. Along the way he revisits the decades he spent in service, the employer he defended, and the housekeeper he never quite allowed himself to love. A masterwork of restraint, memory, and the dignity we build to hide our regrets.',
    quotes: [
      'What is the point in worrying oneself too much about what one could or could not have done to control the course one\u2019s life took?',
      'The evening\u2019s the best part of the day.',
    ],
    cover: { bg: '#34483b', fg: C, accent: '#a4774f', pattern: 'frame' },
  },
  {
    id: 'middlemarch',
    title: 'Middlemarch',
    author: 'George Eliot',
    year: 1871,
    genre: 'Classics',
    pages: 880,
    rating: 4.3,
    ratings: 24011,
    publisher: 'Blackwood & Sons',
    blurb: 'A study of provincial life, ambition, and the unhistoric acts that make the world good.',
    description:
      'Set in a fictional Midlands town on the eve of the Reform Act, Middlemarch follows the idealistic Dorothea Brooke, the ambitious young doctor Tertius Lydgate, and a whole community of lives entangled by marriage, money, and hope. Generous, wise, and deeply humane, it remains one of the great novels in the English language.',
    quotes: [
      'For the growing good of the world is partly dependent on unhistoric acts.',
      'What do we live for, if it is not to make life less difficult for each other?',
    ],
    cover: { bg: '#713b42', fg: P, accent: '#d9b98a', pattern: 'arch' },
  },
  {
    id: 'rebecca',
    title: 'Rebecca',
    author: 'Daphne du Maurier',
    year: 1938,
    genre: 'Mystery',
    pages: 410,
    rating: 4.3,
    ratings: 31220,
    publisher: 'Victor Gollancz',
    blurb: 'Last night I dreamt I went to Manderley again.',
    description:
      'A shy young woman marries the brooding widower Maxim de Winter and arrives at Manderley, his grand Cornish estate, only to find it still haunted by the memory of his first wife. Gothic, suspenseful, and psychologically acute, Rebecca is a novel of jealousy and the stories houses keep.',
    quotes: ['Last night I dreamt I went to Manderley again.', 'I am glad it cannot happen twice, the fever of first love.'],
    cover: { bg: '#292721', fg: '#d9b98a', accent: '#713b42', pattern: 'circle' },
  },
  {
    id: 'secret',
    title: 'The Secret History',
    author: 'Donna Tartt',
    year: 1992,
    genre: 'Fiction',
    pages: 559,
    rating: 4.2,
    ratings: 42876,
    publisher: 'Alfred A. Knopf',
    blurb: 'A circle of classics students at a Vermont college, and the beauty that turns to terror.',
    description:
      'Under the influence of a charismatic professor, a group of clever, eccentric misfits at an elite New England college discover a way of thinking and living far removed from their peers. But their search for transcendence leads them across a line, and into a darkness from which none of them will return unchanged.',
    quotes: ['Beauty is terror. Whatever we call beautiful, we quiver before it.'],
    cover: { bg: C, fg: '#292721', accent: '#713b42', pattern: 'diamond', serif: 'brand' },
  },
  {
    id: 'stoner',
    title: 'Stoner',
    author: 'John Williams',
    year: 1965,
    genre: 'Fiction',
    pages: 288,
    rating: 4.4,
    ratings: 15620,
    publisher: 'Viking Press',
    blurb: 'The quiet, unremarkable, extraordinary life of a Missouri English professor.',
    description:
      'William Stoner enters the University of Missouri to study agriculture and instead falls in love with literature. What follows is a life of small triumphs and private disappointments, rendered with such tenderness and clarity that an ordinary existence becomes luminous. A once-forgotten novel now cherished by readers everywhere.',
    quotes: ['In his forty-third year William Stoner learned what others, much younger, had learned before him: that the person one loves at first is not the person one loves at last.'],
    cover: { bg: '#a4774f', fg: P, accent: '#292721', pattern: 'band' },
  },
  {
    id: 'piranesi',
    title: 'Piranesi',
    author: 'Susanna Clarke',
    year: 2020,
    genre: 'Fantasy',
    pages: 272,
    rating: 4.3,
    ratings: 28913,
    publisher: 'Bloomsbury',
    blurb: 'A man lives in a House of infinite halls, statues, and tides.',
    description:
      'Piranesi has always lived in the House: an endless labyrinth of marble halls lined with thousands of statues, its lower floors washed by an imprisoned ocean. He keeps meticulous journals of its tides and stars. But messages begin to appear, and the truth of his world starts to unravel. A strange, beautiful, consoling book.',
    quotes: ['The Beauty of the House is immeasurable; its Kindness infinite.'],
    cover: { bg: '#3f5a63', fg: P, accent: '#d9b98a', pattern: 'grid' },
  },
  {
    id: 'janeeyre',
    title: 'Jane Eyre',
    author: 'Charlotte Bront\u00eb',
    year: 1847,
    genre: 'Romance',
    pages: 532,
    rating: 4.2,
    ratings: 51004,
    publisher: 'Smith, Elder & Co.',
    blurb: 'I am no bird; and no net ensnares me.',
    description:
      'Orphaned and mistreated, Jane Eyre grows into a woman of fierce integrity. As governess at Thornfield Hall she falls in love with its brooding master, Mr. Rochester, until a secret in the attic forces her to choose between love and self-respect. A landmark of passion and independence.',
    quotes: ['I am no bird; and no net ensnares me: I am a free human being with an independent will.'],
    cover: { bg: '#5b2b33', fg: '#e6d8bd', accent: '#a4774f', pattern: 'frame', serif: 'brand' },
  },
  {
    id: 'lefthand',
    title: 'The Left Hand of Darkness',
    author: 'Ursula K. Le Guin',
    year: 1969,
    genre: 'Science Fiction',
    pages: 304,
    rating: 4.1,
    ratings: 19876,
    publisher: 'Ace Books',
    blurb: 'An envoy on a frozen world where gender is fluid.',
    description:
      'Genly Ai is sent to the icebound planet Gethen to persuade its nations to join an interplanetary alliance. Its people are ambisexual, without fixed gender, and Genly must confront his own assumptions to survive a treacherous political landscape and an epic journey across the ice.',
    quotes: ['It is good to have an end to journey toward; but it is the journey that matters, in the end.'],
    cover: { bg: '#e6d8bd', fg: '#34483b', accent: '#713b42', pattern: 'sun' },
  },
  {
    id: 'meditations',
    title: 'Meditations',
    author: 'Marcus Aurelius',
    year: 180,
    genre: 'Philosophy',
    pages: 254,
    rating: 4.3,
    ratings: 22104,
    publisher: 'Penguin Classics',
    blurb: 'Private notes of a Roman emperor on duty, mortality, and calm.',
    description:
      'Written as a private journal by the emperor Marcus Aurelius, these reflections on Stoic philosophy were never meant for publication. They offer practical counsel on how to meet adversity, act with integrity, and find tranquility in a world one cannot control.',
    quotes: ['You have power over your mind \u2014 not outside events. Realize this, and you will find strength.'],
    cover: { bg: '#292721', fg: '#e6d8bd', accent: '#a4774f', pattern: 'arch' },
  },
  {
    id: 'leaves',
    title: 'Leaves of Grass',
    author: 'Walt Whitman',
    year: 1855,
    genre: 'Poetry',
    pages: 456,
    rating: 4.1,
    ratings: 9822,
    publisher: 'Self-published',
    blurb: 'I celebrate myself, and sing myself.',
    description:
      'Whitman revised and expanded this collection throughout his life, creating a sprawling, democratic hymn to the body, the soul, and the American landscape. Its free verse broke every rule of its time and opened a door for modern poetry.',
    quotes: ['I exist as I am, that is enough.', 'Do I contradict myself? Very well then I contradict myself.'],
    cover: { bg: '#4b6142', fg: P, accent: '#d9b98a', pattern: 'waves' },
  },
  {
    id: 'hillhouse',
    title: 'The Haunting of Hill House',
    author: 'Shirley Jackson',
    year: 1959,
    genre: 'Horror',
    pages: 246,
    rating: 4.0,
    ratings: 17403,
    publisher: 'Viking Press',
    blurb: 'Whatever walked there, walked alone.',
    description:
      'Four seekers arrive at a notoriously unfriendly old mansion: a scholar of the occult, a bohemian, the heir to the house, and the lonely Eleanor Vance. As strange phenomena multiply, the house seems to choose one of them for its own. The defining haunted-house novel.',
    quotes: ['No live organism can continue for long to exist sanely under conditions of absolute reality.'],
    cover: { bg: '#1f2a24', fg: '#d9b98a', accent: '#713b42', pattern: 'diamond' },
  },
  {
    id: 'guns',
    title: 'The Guns of August',
    author: 'Barbara W. Tuchman',
    year: 1962,
    genre: 'History',
    pages: 640,
    rating: 4.2,
    ratings: 8764,
    publisher: 'Macmillan',
    blurb: 'The first month of the Great War, hour by hour.',
    description:
      'Winner of the Pulitzer Prize, Tuchman\u2019s account of the opening month of the First World War reveals how miscalculation, pride, and outdated plans pulled the great powers into catastrophe. Narrative history at its most vivid.',
    quotes: ['Nothing so comforts the military mind as the maxim of a great but dead general.'],
    cover: { bg: '#8a4a3c', fg: P, accent: '#292721', pattern: 'stripes' },
  },
  {
    id: 'roomview',
    title: 'A Room with a View',
    author: 'E. M. Forster',
    year: 1908,
    genre: 'Romance',
    pages: 256,
    rating: 3.9,
    ratings: 12058,
    publisher: 'Edward Arnold',
    blurb: 'Florence, a missing view, and a young woman awakening.',
    description:
      'On holiday in Florence, Lucy Honeychurch meets the unconventional Emersons, and her ordered Edwardian world begins to tilt. Back in Surrey she must choose between propriety and passion. Witty, warm, and full of light.',
    quotes: ['Life is easy to chronicle, but bewildering to practice.'],
    cover: { bg: '#e8c9a8', fg: '#713b42', accent: '#34483b', pattern: 'sun', serif: 'brand' },
  },
  {
    id: 'rose',
    title: 'The Name of the Rose',
    author: 'Umberto Eco',
    year: 1980,
    genre: 'Mystery',
    pages: 536,
    rating: 4.2,
    ratings: 16331,
    publisher: 'Bompiani',
    blurb: 'Murder in a medieval abbey with a forbidden library.',
    description:
      'In 1327, Brother William of Baskerville arrives at a wealthy Italian abbey to investigate a series of mysterious deaths. The trail leads into the abbey\u2019s labyrinthine library, where knowledge itself may be the motive. A detective story, a philosophical novel, and a love letter to books.',
    quotes: ['Books are not made to be believed, but to be subjected to inquiry.'],
    cover: { bg: '#5e4630', fg: '#e6d8bd', accent: '#d9b98a', pattern: 'grid' },
  },
  {
    id: 'giovanni',
    title: "Giovanni's Room",
    author: 'James Baldwin',
    year: 1956,
    genre: 'Fiction',
    pages: 169,
    rating: 4.3,
    ratings: 14420,
    publisher: 'Dial Press',
    blurb: 'An American in Paris, and a love he cannot bring himself to claim.',
    description:
      'David, a young American in 1950s Paris, waits for his fianc\u00e9e to return from Spain and meets Giovanni, an Italian bartender. Over one night that becomes many, Baldwin writes with devastating clarity about desire, shame, and the cost of hiding from oneself.',
    quotes: ['You don\u2019t have a home until you leave it and then, when you have left it, you never can go back.'],
    cover: { bg: '#b5835a', fg: '#292721', accent: P, pattern: 'plain' },
  },
  {
    id: 'orbital',
    title: 'Orbital',
    author: 'Samantha Harvey',
    year: 2023,
    genre: 'Fiction',
    pages: 136,
    rating: 3.9,
    ratings: 6210,
    publisher: 'Jonathan Cape',
    blurb: 'Sixteen orbits of the Earth in a single day aboard the space station.',
    description:
      'Six astronauts circle the Earth aboard the International Space Station, watching sixteen sunrises and sunsets in a single day. A slender, lyrical meditation on our planet, its fragility, and the people who leave it to look back.',
    quotes: ['A sunrise every ninety minutes, and still they are not used to it.'],
    cover: { bg: '#2b3644', fg: '#e6d8bd', accent: '#a4774f', pattern: 'circle' },
  },
  {
    id: 'james',
    title: 'James',
    author: 'Percival Everett',
    year: 2024,
    genre: 'Fiction',
    pages: 303,
    rating: 4.4,
    ratings: 9104,
    publisher: 'Doubleday',
    blurb: 'Huckleberry Finn, retold by the man called Jim.',
    description:
      'A brilliant reimagining of the Mississippi River journey, told from the perspective of the enslaved man Jim, who reveals himself as a sharp, witty, and fiercely loving narrator. Daring, funny, and devastating by turns.',
    quotes: ['The written word was a kind of freedom.'],
    cover: { bg: P, fg: '#292721', accent: '#713b42', pattern: 'band' },
  },
  {
    id: 'intermezzo',
    title: 'Intermezzo',
    author: 'Sally Rooney',
    year: 2024,
    genre: 'Fiction',
    pages: 448,
    rating: 4.0,
    ratings: 7340,
    publisher: 'Faber & Faber',
    blurb: 'Two grieving brothers, and the intricate games of love and chess.',
    description:
      'After their father\u2019s death, Peter, a Dublin lawyer, and Ivan, a competitive chess player, navigate grief, rivalry, and unexpected love. Rooney\u2019s most expansive novel yet.',
    quotes: ['Life is precious and fleeting, and we should treat one another tenderly.'],
    cover: { bg: '#713b42', fg: '#e6d8bd', accent: '#e6d8bd', pattern: 'grid' },
  },
  {
    id: 'master',
    title: 'The Master and Margarita',
    author: 'Mikhail Bulgakov',
    year: 1967,
    genre: 'Fantasy',
    pages: 412,
    rating: 4.3,
    ratings: 13650,
    publisher: 'YMCA Press',
    blurb: 'The Devil visits Soviet Moscow, with a talking cat in tow.',
    description:
      'When Woland, a mysterious professor of black magic, arrives in 1930s Moscow with his outrageous retinue, the city\u2019s literary establishment is thrown into chaos. Interwoven is the story of Pontius Pilate and a love that defies everything.',
    quotes: ['Manuscripts don\u2019t burn.'],
    cover: { bg: '#292721', fg: '#c9584f', accent: '#a4774f', pattern: 'sun' },
  },
  {
    id: 'sargasso',
    title: 'Wide Sargasso Sea',
    author: 'Jean Rhys',
    year: 1966,
    genre: 'Classics',
    pages: 171,
    rating: 3.8,
    ratings: 5401,
    publisher: 'Andr\u00e9 Deutsch',
    blurb: 'The woman in the attic, given her own story.',
    description:
      'Antoinette Cosway grows up in post-emancipation Jamaica, a Creole heiress caught between worlds. Married to an unnamed Englishman, she is slowly unmade. Rhys\u2019s answer to Jane Eyre is lush, feverish, and unforgettable.',
    quotes: ['There is always the other side, always.'],
    cover: { bg: '#34483b', fg: '#e8c9a8', accent: '#c9584f', pattern: 'waves' },
  },
  {
    id: 'trumpet',
    title: 'The Hearing Trumpet',
    author: 'Leonora Carrington',
    year: 1974,
    genre: 'Fantasy',
    pages: 200,
    rating: 4.0,
    ratings: 2908,
    publisher: 'Flammarion',
    blurb: 'A ninety-two-year-old woman, a retirement home, and the Holy Grail.',
    description:
      'Marian Leatherby is ninety-two, toothless, and nearly deaf, until a friend gives her a hearing trumpet. Committed to a strange institution for elderly women, she uncovers a surreal plot involving a winking abbess and the Holy Grail. A surrealist delight.',
    quotes: ['Old women are dangerous.'],
    cover: { bg: '#d9b98a', fg: '#5b2b33', accent: '#34483b', pattern: 'circle', serif: 'brand' },
  },
  {
    id: 'frankenstein',
    title: 'Frankenstein',
    author: 'Mary Shelley',
    year: 1818,
    genre: 'Horror',
    pages: 280,
    rating: 3.9,
    ratings: 38102,
    publisher: 'Lackington & Co.',
    blurb: 'A creator, his creature, and the question of who is monstrous.',
    description:
      'Victor Frankenstein, a young scientist, assembles a living being and recoils in horror from what he has made. Abandoned, the creature seeks understanding, then revenge. Written when Shelley was eighteen, it is the founding text of science fiction.',
    quotes: ['Beware; for I am fearless, and therefore powerful.'],
    cover: { bg: '#4a4f45', fg: '#e6d8bd', accent: '#a4774f', pattern: 'stripes' },
  },
  {
    id: 'bluets',
    title: 'Bluets',
    author: 'Maggie Nelson',
    year: 2009,
    genre: 'Poetry',
    pages: 95,
    rating: 4.3,
    ratings: 4120,
    publisher: 'Wave Books',
    blurb: 'Two hundred and forty propositions about the color blue.',
    description:
      'In a series of numbered prose poems, Nelson meditates on the color blue, heartbreak, a friend\u2019s paralysis, and the strange consolations of attention. Intimate, philosophical, and quietly radiant.',
    quotes: ['Suppose I were to begin by saying that I had fallen in love with a color.'],
    cover: { bg: '#2f4a6b', fg: '#e6d8bd', accent: '#e6d8bd', pattern: 'plain' },
  },
]

export const bookById = (id: string) => BOOKS.find((b) => b.id === id)!

export type Reader = {
  id: string
  name: string
  handle: string
  bio: string
  tone: string
  books: number
  followers: number
}

export const READERS: Reader[] = [
  { id: 'iris', name: 'Iris Calloway', handle: 'marginalia', bio: 'Annotator of everything. Victorian novels & strong tea.', tone: '#713b42', books: 412, followers: 2840 },
  { id: 'dan', name: 'Daniel Okafor', handle: 'dogeared_dan', bio: 'I dog-ear pages and I am not sorry.', tone: '#34483b', books: 189, followers: 961 },
  { id: 'mei', name: 'Mei Lin', handle: 'thequietshelf', bio: 'Slow reader. Poetry on Sundays.', tone: '#a4774f', books: 276, followers: 1502 },
  { id: 'tomas', name: 'Tom\u00e1s Rivera', handle: 'lamplight', bio: 'Night-shift reader. Gothic & noir.', tone: '#5e4630', books: 330, followers: 1204 },
  { id: 'harriet', name: 'Harriet Blume', handle: 'inkandoak', bio: 'Rare-book dealer. Ask me about first editions.', tone: '#3f5a63', books: 640, followers: 5310 },
  { id: 'sol', name: 'Sol Ademi', handle: 'sol.reads', bio: 'Science fiction & stubborn optimism.', tone: '#8a4a3c', books: 154, followers: 410 },
]

export const readerById = (id: string) => READERS.find((r) => r.id === id)!

export const ME = {
  name: 'Eleanor Marsh',
  handle: 'eleanor.reads',
  bio: 'Reader of long Victorian novels and short Sunday poems. Collecting marginalia since 2009.',
  location: 'Edinburgh',
  since: 'Reader since 2021',
  genres: ['Classics', 'Fiction', 'Poetry', 'Mystery'],
  authors: ['George Eliot', 'Kazuo Ishiguro', 'Ursula K. Le Guin'],
  favorites: ['middlemarch', 'remains', 'piranesi', 'stoner'],
  followers: 348,
  following: 212,
}

export type Activity = {
  id: string
  reader: string
  kind: 'review' | 'finished' | 'milestone' | 'shelved' | 'started'
  book: string
  rating?: number
  text?: string
  meta?: string
  time: string
  likes: number
  comments: number
}

export const ACTIVITY: Activity[] = [
  {
    id: 'a1',
    reader: 'iris',
    kind: 'review',
    book: 'stoner',
    rating: 5,
    text: 'A whole life, rendered without a single false note. I closed it and sat in the dark for a long while. Williams makes quiet endurance feel like a kind of heroism.',
    time: '2h',
    likes: 128,
    comments: 14,
  },
  { id: 'a2', reader: 'dan', kind: 'finished', book: 'piranesi', rating: 4.5, text: 'Finished in one rainy afternoon. The House is kind.', time: '4h', likes: 42, comments: 3 },
  { id: 'a3', reader: 'mei', kind: 'milestone', book: 'leaves', meta: '50 books read this year', time: '6h', likes: 96, comments: 11 },
  { id: 'a4', reader: 'tomas', kind: 'review', book: 'rebecca', rating: 4, text: 'Mrs. Danvers remains the most frightening person in literature. The second half moves like a tide going out, then rushing back.', time: '9h', likes: 71, comments: 8 },
  { id: 'a5', reader: 'harriet', kind: 'shelved', book: 'rose', meta: 'Added to \u201cLibraries Within Libraries\u201d', time: '12h', likes: 23, comments: 1 },
  { id: 'a6', reader: 'sol', kind: 'review', book: 'lefthand', rating: 4.5, text: 'The crossing of the Gobrin Ice is one of the great passages in any genre. Le Guin writes friendship like weather.', time: '1d', likes: 54, comments: 6 },
  { id: 'a7', reader: 'iris', kind: 'started', book: 'middlemarch', meta: 'Page 1 of 880. Wish me luck.', time: '1d', likes: 31, comments: 9 },
]

export const REVIEWS: Record<string, { reader: string; rating: number; text: string; likes: number; spoiler?: boolean; time: string }[]> = {
  default: [
    { reader: 'iris', rating: 5, text: 'Every sentence is doing two things at once: telling you what happened, and telling you what the narrator cannot bear to admit. I underlined half the book.', likes: 214, time: 'Mar 02' },
    { reader: 'tomas', rating: 4, text: 'Slower than I expected and better for it. Rewards a patient evening and a second cup of something warm.', likes: 88, time: 'Feb 19' },
    { reader: 'mei', rating: 4.5, text: 'The final chapter is quietly devastating. Do not read the last pages on public transport.', likes: 61, spoiler: true, time: 'Jan 27' },
  ],
}

export type Entry = {
  id: string
  title: string
  body: string
  date: string
  book?: string
  tags: string[]
  draft?: boolean
  kind: 'reflection' | 'note'
}

export const ENTRIES: Entry[] = [
  {
    id: 'e1',
    title: 'On Stevens and the art of not saying',
    body: 'Finished the scene with the letter tonight. Ishiguro never lets Stevens say the thing, and so I find myself saying it for him, out loud, to an empty room. Is restraint a virtue if it costs you everything?',
    date: '2025-03-12',
    book: 'remains',
    tags: ['restraint', 'memory'],
    kind: 'reflection',
  },
  {
    id: 'e2',
    title: 'Dorothea at the window',
    body: 'Chapter 20, Rome. The description of her weeping in the apartment on the Via Sistina. Eliot writes disappointment like architecture: you can walk around inside it.',
    date: '2025-03-08',
    book: 'middlemarch',
    tags: ['chapter notes', 'Eliot'],
    kind: 'note',
  },
  {
    id: 'e3',
    title: 'A Sunday of poems',
    body: 'Read Bluets in the bath, then again in bed. Proposition 1 has lived in my head all week. Note to self: buy the blue notebook.',
    date: '2025-03-02',
    book: 'bluets',
    tags: ['poetry', 'Sunday'],
    kind: 'reflection',
  },
]

export type Quote = { text: string; book: string; page: number }
export const SAVED_QUOTES: Quote[] = [
  { text: 'For the growing good of the world is partly dependent on unhistoric acts.', book: 'middlemarch', page: 838 },
  { text: 'The evening\u2019s the best part of the day.', book: 'remains', page: 240 },
  { text: 'The Beauty of the House is immeasurable; its Kindness infinite.', book: 'piranesi', page: 5 },
]

export type Notice = {
  id: string
  reader: string
  kind: 'like' | 'comment' | 'follow' | 'finished' | 'list'
  text: string
  book?: string
  group: 'Today' | 'Yesterday' | 'This week'
  time: string
  unread?: boolean
}

export const NOTICES: Notice[] = [
  { id: 'n1', reader: 'iris', kind: 'like', text: 'liked your review of', book: 'stoner', group: 'Today', time: '18m', unread: true },
  { id: 'n2', reader: 'tomas', kind: 'comment', text: 'commented on your review of', book: 'stoner', group: 'Today', time: '1h', unread: true },
  { id: 'n3', reader: 'sol', kind: 'follow', text: 'started following you', group: 'Today', time: '3h', unread: true },
  { id: 'n4', reader: 'dan', kind: 'finished', text: 'finished reading', book: 'piranesi', group: 'Yesterday', time: '1d' },
  { id: 'n5', reader: 'harriet', kind: 'list', text: 'shared a reading list with you: \u201cLibraries Within Libraries\u201d', group: 'Yesterday', time: '1d' },
  { id: 'n6', reader: 'mei', kind: 'like', text: 'liked your journal entry \u201cA Sunday of poems\u201d', group: 'This week', time: '4d' },
  { id: 'n7', reader: 'iris', kind: 'comment', text: 'commented on your list \u201cWinter Doorstoppers\u201d', group: 'This week', time: '5d' },
]

export const LISTS = [
  { title: 'Winter Doorstoppers', count: 14, books: ['middlemarch', 'rose', 'secret', 'guns'] },
  { title: 'Houses With Secrets', count: 9, books: ['rebecca', 'hillhouse', 'janeeyre', 'piranesi'] },
  { title: 'Small Books, Long Shadows', count: 11, books: ['giovanni', 'bluets', 'orbital', 'sargasso'] },
]

export const QUOTE_OF_DAY = {
  text: 'A reader lives a thousand lives before he dies. The man who never reads lives only one.',
  author: 'George R. R. Martin',
  source: 'A Dance with Dragons',
}
