package com.gempukku.swccgo.cards.set200.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_200_045_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("saitorr", "200_45");
                    put("han", "1_11");
                    put("luke", "1_19");
                    put("pistol", "1_154");
                    put("saber", "9_90");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void SaitorrKalFasStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("saitorr").getBlueprint();

        assertEquals("Sai'torr Kal Fas", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.SET_0, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertTrue(card.isImmuneToCardTitle("Alter"));
        assertTrue(card.hasVirtualSuffix());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_0);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void SaitorrKalFasDeploysAMatchingWeaponFromReserveDeckOnlyOnItsOwnUniqueCharacterOncePerTurn() {
        var scn = GetScenario();
        var saitorr = scn.GetLSCard("saitorr");
        var han = scn.GetLSCard("han");
        var luke = scn.GetLSCard("luke");
        var pistol = scn.GetLSCard("pistol");
        var saber = scn.GetLSCard("saber");
        var trooper = scn.GetLSCard("trooper");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(saitorr);
        scn.MoveCardsToLocation(dsSite, luke, han, trooper);
        scn.LSActivateForceCheat(6);
        scn.MoveCardsToBottomOfLSReserveDeck(pistol, saber);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(saitorr);
        scn.PassAllResponsesUntil("Choose");
        scn.LSChooseCard(pistol);
        scn.PassAllResponses();
        //Luke is a warrior and could carry it, but it is not a matching weapon for Luke
        assertTrue(scn.IsAttachedTo(han, pistol));
        assertEquals(force - 1, scn.GetLSForcePileCount());
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(saitorr));
    }
}
