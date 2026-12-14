import * as admin from 'firebase-admin';
import { onDocumentCreated, onDocumentDeleted } from 'firebase-functions/v2/firestore';

admin.initializeApp();
const db = admin.firestore();

async function sendPushIfEnabled(
  targetUid: string,
  settingKey: 'likes' | 'comments' | 'follows' | 'friends' | 'digest',
  title: string,
  body: string,
  data: Record<string, string>
) {
  const userSnap = await db.collection('users').doc(targetUid).get();
  if (!userSnap.exists) return;
  const user = userSnap.data() || {};
  const notifSettings = user.settings?.notif || {};
  if (notifSettings[settingKey] === false) return;
  const tokens: string[] = Array.isArray(user.fcmTokens) ? user.fcmTokens : [];
  if (tokens.length === 0) return;

  await admin.messaging().sendEachForMulticast({
    tokens,
    notification: { title, body },
    data,
  });
}

export const onReviewLikeCreated = onDocumentCreated('reviews/{reviewId}/likes/{uid}', async (event) => {
  const reviewId = event.params.reviewId;
  const likerUid = event.params.uid;
  const reviewSnap = await db.collection('reviews').doc(reviewId).get();
  if (!reviewSnap.exists) return;
  const review = reviewSnap.data()!;
  if (review.uid === likerUid) return;

  const likerSnap = await db.collection('users').doc(likerUid).get();
  const liker = likerSnap.data() || {};

  await db.collection('users').doc(review.uid).collection('notifications').add({
    fromUid: likerUid,
    fromName: liker.name || 'A reader',
    fromHandle: liker.handle || 'reader',
    fromTone: liker.tone || '#713b42',
    fromPhotoUrl: liker.photoUrl || '',
    kind: 'like',
    text: 'liked your review of',
    bookId: review.bookId,
    targetId: reviewId,
    read: false,
    createdAt: Date.now(),
  });

  await sendPushIfEnabled(
    review.uid,
    'likes',
    'Shelfy',
    `${liker.name || 'Someone'} liked your review`,
    { route: 'book', bookId: review.bookId }
  );
});

export const onNotificationCreated = onDocumentCreated('users/{uid}/notifications/{noticeId}', async (event) => {
  const data = event.data?.data();
  if (!data) return;
  const kind = data.kind as string;
  const key = kind === 'like' ? 'likes' : kind === 'comment' ? 'comments' : kind === 'follow' ? 'follows' : 'friends';
  await sendPushIfEnabled(
    event.params.uid,
    key,
    'Shelfy',
    `${data.fromName || 'A reader'} ${data.text || ''}`.trim(),
    { route: data.bookId ? 'book' : 'notifications', bookId: data.bookId || '' }
  );
});

export const onShelfWritten = onDocumentDeleted('users/{uid}/shelf/{bookId}', async (event) => {
  const prev = event.data?.data();
  if (!prev?.status) return;
  const field = `shelvedCounts.${prev.status}`;
  await db.collection('books').doc(event.params.bookId).update({
    [field]: admin.firestore.FieldValue.increment(-1),
  }).catch(() => {});
});
