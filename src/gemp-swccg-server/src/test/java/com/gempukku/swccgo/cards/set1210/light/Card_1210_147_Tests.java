package com.gempukku.swccgo.cards.set1210.light;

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
import static org.junit.Assert.assertTrue;

public class Card_1210_147_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("stew", "1210_147");
                    put("owen", "1_22");
                    put("cliegg", "217_32"); // Cliegg Lars
                    put("farm", "1_132");
                    put("hydro", "1210_117");
                    put("crop", "1_12");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                }},
                10, 10,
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
    public void BeruStewStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("stew").getBlueprint();

        assertEquals("Beru Stew", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.LEGACY_BLOCK_1);
        }});
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_1, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void BeruStewUsedActivatesOneForceWithoutALars() {
        var scn = GetScenario();
        var stew = scn.GetLSCard("stew");

        scn.StartGame();
        scn.MoveCardsToLSHand(stew);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSFiller(1), scn.GetLSFiller(2));
        scn.SkipToPhase(Phase.DEPLOY);

        int force = scn.GetLSForcePileCount();
        assertTrue(scn.LSCardPlayAvailable(stew, "Activate 1"));
        scn.LSPlayCard(stew, "Activate 1");
        scn.PassAllResponses();

        assertEquals(force + 1, scn.GetLSForcePileCount());
        assertInZone(Zone.USED_PILE, stew);
    }

    @Test
    public void BeruStewUsedCountsClieggAsALars() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("cliegg"));
        scn.MoveCardsToLSHand(scn.GetLSCard("stew"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.LSCardPlayAvailable(scn.GetLSCard("stew"), "Activate 2"));
    }

    @Test
    public void BeruStewUsedActivatesTwoForceWhenALarsIsOnTable() {
        var scn = GetScenario();
        var stew = scn.GetLSCard("stew");
        var owen = scn.GetLSCard("owen");
        var farm = scn.GetLSCard("farm");

        scn.StartGame();
        scn.MoveLocationToTable(farm);
        scn.MoveCardsToLocation(farm, owen);
        scn.MoveCardsToLSHand(stew);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSFiller(1), scn.GetLSFiller(2), scn.GetLSFiller(3));
        scn.SkipToPhase(Phase.DEPLOY);

        int force = scn.GetLSForcePileCount();
        assertTrue(scn.LSCardPlayAvailable(stew, "Activate 2"));
        scn.LSPlayCard(stew, "Activate 2");
        scn.PassAllResponses();

        assertEquals(force + 2, scn.GetLSForcePileCount());
        assertInZone(Zone.USED_PILE, stew);
    }

    @Test
    public void BeruStewUsedAddsDeviceDestinyToTotalPowerDuringBattleAtAFarm() {
        var scn = GetScenario();
        var stew = scn.GetLSCard("stew");
        var farm = scn.GetLSCard("farm");
        var hydro = scn.GetLSCard("hydro");

        scn.StartGame();
        scn.MoveLocationToTable(farm);
        scn.AttachCardsTo(farm, hydro);
        scn.MoveCardsToLocation(farm, scn.GetLSCard("luke"), scn.GetDSCard("vader"));
        scn.MoveCardsToLSHand(stew);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(farm);
        scn.PassAllResponses();
        int power = scn.GetLSTotalPower();
        assertTrue(scn.LSCardPlayAvailable(stew, "Add device destiny"));
        scn.LSPlayCard(stew, "Add device destiny");
        scn.LSChooseCard(hydro);
        scn.PassAllResponses();

        assertEquals(power + hydro.getBlueprint().getDestiny(), scn.GetLSTotalPower(), scn.epsilon);
        assertTrue(scn.GetLSUsedPile().contains(stew));
        assertEquals(farm, hydro.getAttachedTo());
    }

    @Test
    public void BeruStewLostPlacesACropOutOfPlayAfterBattleDestiniesToMakeAttritionAgainstYouZero() {
        var scn = GetScenario();
        var stew = scn.GetLSCard("stew");
        var farm = scn.GetLSCard("farm");
        var hydro = scn.GetLSCard("hydro");
        var crop = scn.GetLSCard("crop");

        scn.StartGame();
        scn.MoveLocationToTable(farm);
        scn.AttachCardsTo(farm, hydro);
        scn.StackCardsOn(hydro, crop);
        scn.MoveCardsToLocation(farm, scn.GetLSCard("luke"), scn.GetLSCard("owen"), scn.GetDSCard("vader"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.MoveCardsToLSHand(stew);
        scn.PrepareLSDestiny(4);
        scn.PrepareDSDestiny(5);

        scn.LSInitiateBattle(farm);
        scn.SkipToPowerSegment();
        scn.LSExpectDecision("battle destiny?");
        scn.LSChooseYes();
        scn.PassDestinyDrawResponses();
        scn.PassResponses("BATTLE_DESTINY_DRAWS_COMPLETE_FOR_PLAYER");
        scn.DSExpectDecision("battle destiny?");
        scn.DSChooseYes();
        scn.PassDestinyDrawResponses();
        scn.PassResponses("BATTLE_DESTINY_DRAWS_COMPLETE_FOR_PLAYER");
        scn.DSExpectDecision("BATTLE_DESTINY_DRAWS_COMPLETE_FOR_BOTH");
        scn.DSPass();
        assertTrue(scn.LSCardPlayAvailable(stew, "Place"));
        scn.LSPlayCard(stew, "Place");
        scn.PassAllResponses();

        assertEquals(Zone.OUT_OF_PLAY, crop.getZone());
        assertTrue(scn.GetLSLostPile().contains(stew));
        var battle = scn.gameState().getBattleState();
        assertEquals(0, battle.getAttritionTotal(scn.game(), scn.LS), scn.epsilon);
        assertEquals(4, battle.getAttritionTotal(scn.game(), scn.DS), scn.epsilon);
    }
}
