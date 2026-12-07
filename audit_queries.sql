-- Complete attempt history, including attempts hidden by the latest-pair UI view.
SELECT e.enrollment_id, m.name AS member, c.name AS class,
       e.enrolled_on, e.status, e.cancelled_on
FROM enrollment e JOIN member m USING(member_id) JOIN gym_class c USING(class_id)
ORDER BY m.name, c.name, e.enrollment_id;

-- This should return no rows after application-mediated writes.
SELECT c.name, c.capacity, COUNT(e.enrollment_id) AS confirmed
FROM gym_class c LEFT JOIN enrollment e
 ON e.class_id=c.class_id AND e.status='Confirmed'
GROUP BY c.class_id,c.name,c.capacity
HAVING COUNT(e.enrollment_id) > c.capacity;

-- No duplicate confirmed member/class pairs.
SELECT member_id,class_id,COUNT(*) FROM enrollment
WHERE status='Confirmed' GROUP BY member_id,class_id HAVING COUNT(*)>1;
