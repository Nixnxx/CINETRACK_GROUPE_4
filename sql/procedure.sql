CREATE OR REPLACE PROCEDURE annuler_billet(p_id_billet INT)
LANGUAGE plpgsql
AS $$
BEGIN
    UPDATE billet
    SET statut = 'annule'
    WHERE id_billet = p_id_billet AND statut = 'valide';

    IF NOT FOUND THEN
        RAISE EXCEPTION 'Billet % introuvable ou deja annule', p_id_billet;
    END IF;
END;
$$;