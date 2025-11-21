-- vérifications initiales
SELECT statut, COUNT(hash) FROM emailuser GROUP BY statut;
SELECT emailenvoye, COUNT(hash) as count_in_reabonnement FROM emailuser WHERE statut='REABONNEMENT' GROUP BY emailenvoye ;

-- redressement
UPDATE emailuser SET statut = 'ACTIF', emailenvoye = true WHERE statut = 'REABONNEMENT';

-- vérifications finales
SELECT statut, COUNT(hash) FROM emailuser GROUP BY statut;
SELECT emailenvoye, COUNT(hash) FROM emailuser WHERE statut='REABONNEMENT' GROUP BY emailenvoye ;
