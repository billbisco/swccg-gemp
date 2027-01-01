package com.gempukku.swccgo.cards.set11.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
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
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_11_089_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("obi", "1_21");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("card", "11_89");
                    put("vader", "1_168");
                    put("saber", "1_324");
                    put("circle", "1_271");
                    put("other", "1_249");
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
    public void VadersAngerStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Vader's Anger", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.TATOOINE, card.getExpansionSet());
        assertEquals(Rarity.C, card.getRarity());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.TATOOINE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Vader's Lightsaber targets Luke; two destinies are drawn and Vader's Anger is played on the first if asked. */
    private boolean HitsLuke(boolean play) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"), scn.GetDSCard("vader"));
        scn.AttachCardsTo(scn.GetDSCard("vader"), scn.GetDSCard("saber"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        int defense = scn.GetDefense(scn.GetLSCard("luke"));
        assertEquals(4, defense);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.PrepareDSDestiny(2);
        scn.PrepareDSDestiny(2);
        scn.DSUseCardAction(scn.GetDSCard("saber"));
        scn.DSChooseCard(scn.GetLSCard("luke"));
        for (int i = 0; i < 30 && !(scn.DSAnyDecisionsAvailable() && scn.DSCardPlayAvailable(scn.GetDSCard("card"))); ++i)
            scn.PlayerPass(scn.GetDecidingPlayer());
        if (play) {
            scn.DSPlayCard(scn.GetDSCard("card"));
            scn.PassAllResponses();
            assertInZone(Zone.TOP_OF_USED_PILE, scn.GetDSCard("card"));
        }
        scn.PassAllResponses();
        return scn.GetLSCard("luke").isHit();
    }

    @Test
    public void VadersAngerUsedAddsOneToYourLightsaberWeaponDestiny() {
        assertTrue(HitsLuke(true));
        assertFalse(HitsLuke(false));
    }

    @Test
    public void VadersAngerLostPlacesTopCardOfUsedPileOnReserveDeckWhenDuelInitiated() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("obi"), scn.GetDSCard("vader"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"), scn.GetDSCard("circle"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfDSUsedPile(scn.GetDSCard("other"));
        scn.DSPlayCard(scn.GetDSCard("circle"));
        scn.DSChooseCard(scn.GetLSCard("obi"));
        scn.DSChooseCard(scn.GetDSCard("vader"));
        for (int i = 0; i < 8 && !(scn.DSAnyDecisionsAvailable() && scn.DSAnyActionsAvailable() && scn.DSCardPlayAvailable(scn.GetDSCard("card"))); ++i)
            scn.PlayerPass(scn.GetDecidingPlayer());
        var top = scn.GetTopOfDSUsedPile();
        int reserve = scn.GetDSReserveDeckCount();
        scn.DSPlayCard(scn.GetDSCard("card"));
        scn.PassCardPlayResponses();
        scn.PassResponses("optional");
        assertEquals(reserve + 1, scn.GetDSReserveDeckCount());
        assertEquals(top, scn.GetTopOfDSReserveDeck());
    }
}
