package com.gempukku.swccgo.cards.set5.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_5_121_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("saber", "3_71");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("armless", "5_121");
                    put("vader", "1_168");
                    put("vsaber", "1_324");
                    put("tarkin", "1_179");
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
    public void MostlyArmlessStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("armless").getBlueprint();

        assertEquals("Mostly Armless", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.CLOUD_CITY, card.getExpansionSet());
        assertEquals(Rarity.R, card.getRarity());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.IMMEDIATE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CLOUD_CITY);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DISARMING_CARD);
        }});
    }

    private boolean DSOffered(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.DSAnyDecisionsAvailable() && scn.DSCardActionAvailable(card);
    }

    @Test
    public void MostlyArmlessDisarmsOpponentsCharacterAndCostsOpponentOneForceEachOfTheirTurns() {
        var scn = GetScenario();
        var armless = scn.GetDSCard("armless");
        var vader = scn.GetDSCard("vader");
        var vsaber = scn.GetDSCard("vsaber");
        var luke = scn.GetLSCard("luke");
        var saber = scn.GetLSCard("saber");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, vader, luke);
        scn.AttachCardsTo(vader, vsaber);
        scn.AttachCardsTo(luke, saber);
        scn.MoveCardsToDSHand(armless);
        scn.LSActivateForceCheat(1);
        scn.StartBattleAndSkipToWeaponsSegment(VirtualTableScenario.DS, site);
        scn.SkipToDamageSegment(false);
        scn.DSDeployCard(armless);
        scn.DSChooseCard(luke);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(luke, armless));
        assertInZone(Zone.LOST_PILE, saber);
        assertTrue(luke.isDisarmed());
        assertEquals(2, scn.GetPower(luke));

        //test2: at the end of the opponent's turn, not of yours
        scn.LSPayRemainingBattleDamageFromReserveDeck();
        int lost = scn.GetLSLostPileCount();
        scn.SkipToLSTurn(Phase.DRAW);
        assertEquals(lost, scn.GetLSLostPileCount()); //test2
        scn.PassDrawActions();
        scn.PassAllResponses();
        scn.LSPayForceLossFromReserveDeck();
        assertEquals(lost + 1, scn.GetLSLostPileCount()); //test2
    }

    @Test
    public void MostlyArmlessRequiresWinningCharacterWithLightsaber() {
        var scn = GetScenario();
        var armless = scn.GetDSCard("armless");
        var vader = scn.GetDSCard("vader");
        var luke = scn.GetLSCard("luke");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, vader, luke);
        scn.MoveCardsToDSHand(armless);
        scn.LSActivateForceCheat(1);
        scn.StartBattleAndSkipToWeaponsSegment(VirtualTableScenario.DS, site);
        scn.SkipToDamageSegment(false);
        assertFalse(DSOffered(scn, armless));
    }
}
