package com.gempukku.swccgo.cards.set601.dark;

import com.gempukku.swccgo.common.CardSubtype;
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
import static org.junit.Assert.assertTrue;

public class Card_601_098_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("foe", "1_28");
                    put("trooper", "1_28");
                    put("disarmed", "1_48");
                    put("sense", "1_109");
                    put("obi", "1_21");
                }},
                new HashMap<>() {{
                    put("card", "601_98");
                    put("vader", "1_168");
                    put("saber", "1_324");
                    put("tk", "1_194");
                    put("rifle", "1_317");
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
    public void WeaponLevitationTheEmpiresBackStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Weapon Levitation & The Empire's Back", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.LEGACY, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.LEGACY_BLOCK_6);
            add(Icon.CLOUD_CITY);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario InBattle() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"), scn.GetLSCard("foe"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.MoveCardsToTopOfDSUsedPile(scn.GetDSCard("saber"));
        return scn;
    }

    @Test
    public void WeaponLevitationAndTheEmpiresBackAddsPrintedDestinyOfWeaponFromUsedPileToTotalPower() {
        var scn = InBattle();
        scn.ApplyAdHocModifier(new com.gempukku.swccgo.logic.modifiers.DestinyModifier(null, scn.GetDSCard("saber"), 3));
        float power = scn.GetDSTotalPower();
        scn.DSPlayCard(scn.GetDSCard("card"));
        scn.PassAllResponses();
        scn.DSChooseCard(scn.GetDSCard("saber"));
        scn.LSDismissRevealedCards();
        scn.PassAllResponses();
        assertEquals(power + scn.GetDSCard("saber").getBlueprint().getDestiny(), scn.GetDSTotalPower(), scn.epsilon);
    }

    @Test
    public void WeaponLevitationAndTheEmpiresBackCancelsDisarmedAndMayBeSensed() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"), scn.GetLSCard("obi"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.AttachCardsTo(scn.GetDSCard("vader"), scn.GetLSCard("disarmed"));
        scn.GetDSCard("vader").setDisarmed(true);
        scn.MoveCardsToLSHand(scn.GetLSCard("sense"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPlayCard(scn.GetDSCard("card"));
        scn.DSChooseCard(scn.GetDSCard("vader"));
        assertTrue(scn.LSCardPlayAvailable(scn.GetLSCard("sense")));
    }

    @Test
    public void WeaponLevitationAndTheEmpiresBackDeploysOrRetrievesVaderForOneForce() {
        for (boolean lost : new boolean[]{true, false}) {
            var scn = GetScenario();
            scn.StartGame();
            scn.MoveCardsToDSHand(scn.GetDSCard("card"));
            scn.EnsureDSForcePile(10);
            scn.MoveCardsToTopOfDSLostPile(lost ? scn.GetDSCard("vader") : scn.GetDSCard("tk"));
            scn.SkipToPhase(Phase.DEPLOY);
            if (!lost)
                scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("vader"));
            int force = scn.GetDSForcePileCount();
            scn.DSPlayCard(scn.GetDSCard("card"), lost ? "Retrieve" : "Deploy");
            scn.PassAllResponses();
            assertEquals(force - 1, scn.GetDSForcePileCount());
            assertTrue(scn.DSHasCardChoiceAvailable(scn.GetDSCard("vader")));
        }
    }
}
