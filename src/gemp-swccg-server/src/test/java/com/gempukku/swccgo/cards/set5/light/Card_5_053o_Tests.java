package com.gempukku.swccgo.cards.set5.light;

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
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Innocent Scoundrel */
public class Card_5_053o_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "5_53o");
                    put("han", "1_11");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("vader", "108_6");
                    put("choice", "5_119");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                "anything_goes");
    }

    @Test
    public void InnocentScoundrelPrintedStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Innocent Scoundrel", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.CLOUD_CITY, card.getExpansionSet());
        assertEquals(Rarity.U, card.getRarity());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.CLOUD_CITY);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Vader targets Han, a gambler, with his lightsaber; Innocent Scoundrel is played and Dark Side answers with this option. */
    private VirtualTableScenario GetPlayed(String option) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("han"), scn.GetLSCard("luke"), scn.GetDSCard("vader"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.PrepareDSDestiny(5);
        scn.PrepareDSDestiny(5);
        scn.DSUseCardAction(scn.GetDSCard("vader"), "Fire");
        scn.DSChooseCard(scn.GetLSCard("han"));
        for (int i = 0; i < 40 && !(scn.GetDecidingPlayer().equals(VirtualTableScenario.LS) && scn.LSCardActionAvailable(scn.GetLSCard("card"))); i++)
            scn.PlayerPass(scn.GetDecidingPlayer());
        scn.LSPlayCard(scn.GetLSCard("card"));
        scn.PassAllResponses();
        scn.DSChooseOption(option);
        scn.PassAllResponses();
        return scn;
    }

    @Test
    public void InnocentScoundrelPrintedUsedLetsOpponentSelectNewTargetForWeapon() {
        //Luke is the only other target
        var scn = GetPlayed("Select a new target");
        assertTrue(scn.GetLSCard("luke").isHit());
        assertFalse(scn.GetLSCard("han").isHit());
        assertTrue(scn.GetLSUsedPile().contains(scn.GetLSCard("card")));
    }

    @Test
    public void InnocentScoundrelPrintedUsedLetsOpponentLoseTwoForceInstead() {
        var scn = GetPlayed("Lose 2 Force");
        int lost = scn.GetDSLostPileCount();
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(lost + 2, scn.GetDSLostPileCount());
        assertFalse(scn.GetLSCard("luke").isHit());
    }

    @Test
    public void InnocentScoundrelPrintedLostCancelsEffectDeployedOnHan() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("han"));
        scn.AttachCardsTo(scn.GetLSCard("han"), scn.GetDSCard("choice"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(scn.GetLSCard("card"));
        scn.LSChooseCard(scn.GetDSCard("choice"));
        scn.PassAllResponses();
        assertTrue(scn.GetDSLostPile().contains(scn.GetDSCard("choice")));
        assertTrue(scn.GetLSLostPile().contains(scn.GetLSCard("card")));
    }
}
