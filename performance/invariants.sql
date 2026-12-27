-- Only on this fresh, eight-establishment synthetic fixture.
SELECT 'duplicate_commits',COUNT(*) FROM (SELECT est_id,actor_kind,actor_id,operation,client_key FROM operation_outcome GROUP BY 1,2,3,4,5 HAVING COUNT(*)>1) d;
SELECT 'duplicate_booking',COUNT(*) FROM (SELECT est_id,context_id,inventory_id FROM reservation WHERE context_id IS NOT NULL GROUP BY 1,2,3 HAVING COUNT(*)>1) d;
SELECT 'overlaps',COUNT(*) FROM assignment a JOIN assignment b ON a.id<b.id AND (a.ticket_id=b.ticket_id OR a.counter_id=b.counter_id) AND a.called_at<coalesce(b.ended_at,now(6)) AND b.called_at<coalesce(a.ended_at,now(6));
SELECT 'bad_inventory',COUNT(*) FROM booking_inventory WHERE used_units<0 OR used_units>unit_cap;
SELECT 'invalid_state_or_scope',COUNT(*) FROM assignment a LEFT JOIN ticket t ON t.id=a.ticket_id AND a.est_id=t.est_id LEFT JOIN dispatch_record d ON d.id=a.dispatch_id AND d.est_id=a.est_id AND d.ticket_id=t.id AND d.counter_id=a.counter_id WHERE t.id IS NULL OR d.id IS NULL OR t.status<>'COMPLETED' OR a.status<>'COMPLETED' OR a.started_at IS NULL OR a.ended_at IS NULL OR a.called_at>a.started_at OR a.started_at>a.ended_at OR t.admitted_at>a.called_at;
SELECT 'unattributed',COUNT(*) FROM operation_outcome o LEFT JOIN business_audit a ON o.est_id=a.est_id AND o.actor_id=a.actor_id AND o.operation=a.action AND o.target_id=a.target_id WHERE a.id IS NULL;
SELECT 'bypass_anomaly',COUNT(*) FROM bypass_event WHERE tally_after>2 OR tally_after<>tally_before+1;
SELECT policy,reason,count(*) FROM dispatch_record GROUP BY policy,reason;
SELECT 'served',COUNT(*),COUNT(DISTINCT ticket_id),COUNT(DISTINCT est_id) FROM assignment WHERE status='COMPLETED';
SELECT 'volumes',(SELECT count(*) FROM reservation),(SELECT count(*) FROM ticket),(SELECT count(*) FROM bypass_event),(SELECT count(*) FROM operation_outcome);
SELECT operation,COUNT(*),COUNT(DISTINCT client_key) FROM operation_outcome GROUP BY operation;
SELECT 'missing_operation_audit',COUNT(*) FROM operation_outcome o WHERE NOT EXISTS (SELECT 1 FROM business_audit a WHERE a.est_id=o.est_id AND a.operation_id=o.id);
