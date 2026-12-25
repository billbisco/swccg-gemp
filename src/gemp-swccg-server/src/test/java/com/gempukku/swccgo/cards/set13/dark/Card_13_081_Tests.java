package com.gempukku.swccgo.cards.set13.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;

/** Oppressive Enforcement */
public class Card_13_081_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("local", "7_94"); // Local Defense
                    put("falcon", "1_143"); // Millennium Falcon
                    put("alter", "12_54"); // Alter
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("card", "13_81"); // Oppressive Enforcement
                    put("grabber", "2_128"); // There'll Be Hell To Pay
                    put("presence", "1_227"); // Presence Of The Force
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
    public void OppressiveEnforcementStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Oppressive Enforcement", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(ExpansionSet.REFLECTIONS_III, card.getExpansionSet());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DEFENSIVE_SHIELD);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEFENSIVE_SHIELD);
            add(Icon.REFLECTIONS_III);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void OppressiveEnforcementImmediateEffectsDeployForFree() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var local = scn.GetLSCard("local");
        var falcon = scn.GetLSCard("falcon");
        var grabber = scn.GetDSCard("grabber");

        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(card);
        scn.MoveCardsToDSHand(grabber);
        scn.MoveCardsToLSHand(local);
        scn.SkipToLSTurn(Phase.CONTROL);
        int force = scn.GetDSForcePileCount();
        scn.MoveCardsToTopOfOwnReserveDeck(falcon);
        scn.LSPlayCard(local, "hand");
        scn.DSDeployCard(grabber);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, grabber);
        assertEquals(force, scn.GetDSForcePileCount());
    }

    @Test
    public void OppressiveEnforcementEffectCanceledByAlterGoesToUsedPile() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var alter = scn.GetLSCard("alter");
        var luke = scn.GetLSCard("luke");
        var presence = scn.GetDSCard("presence");
        var lsSite = scn.GetLSStartingLocation();
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(card);
        scn.AttachCardsTo(dsSite, presence);
        scn.MoveCardsToLocation(lsSite, luke);
        scn.MoveCardsToLSHand(alter);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(3);
        scn.PrepareLSDestiny(1);
        scn.LSPlayCard(alter);
        scn.LSChooseCard(presence);
        scn.LSChooseCard(luke);
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_USED_PILE, presence);
    }
}
