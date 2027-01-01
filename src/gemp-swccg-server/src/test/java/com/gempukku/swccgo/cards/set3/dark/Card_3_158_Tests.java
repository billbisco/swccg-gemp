package com.gempukku.swccgo.cards.set3.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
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

public class Card_3_158_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("trooper", "1_28");
                    put("xwing", "1_146");
                    put("speeder", "3_69");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("walker", "3_154");
                    put("pilot", "1_179");
                    put("cannon", "3_158");
                    put("north", "3_149");
                    put("plains", "3_148");
                    put("bantha", "1_307");
                    put("stormtrooper", "1_194");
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
    public void ATATCannonStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("cannon").getBlueprint();

        assertEquals("AT-AT Cannon", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.HOTH, card.getExpansionSet());
        assertEquals(Rarity.U1, card.getRarity());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.VEHICLE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.HOTH);
            add(Icon.WEAPON);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.AT_AT_CANNON);
        }});
    }

    @Test
    public void ATATCannonUsesTwoForceToDeployOnYourATAT() {
        var scn = GetScenario();
        var walker = scn.GetDSCard("walker");
        var pilot = scn.GetDSCard("pilot");
        var cannon = scn.GetDSCard("cannon");
        var bantha = scn.GetDSCard("bantha");
        var plains = scn.GetDSCard("plains");

        scn.StartGame();
        scn.MoveLocationToTable(plains);
        scn.MoveCardsToLocation(plains, walker, bantha);
        scn.BoardAsPilot(walker, pilot);
        scn.MoveCardsToDSHand(cannon);
        scn.SkipToDSTurn(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();

        scn.DSDeployCard(cannon);
        assertFalse(scn.DSHasCardChoiceAvailable(bantha));
        scn.DSChooseCard(walker);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(walker, cannon));
        assertEquals(force - 2, scn.GetDSForcePileCount());
    }

    @Test
    public void ATATCannonAddsOneAgainstCharacterAtAdjacentSiteForTwoForce() {
        var scn = GetScenario();
        var walker = scn.GetDSCard("walker");
        var pilot = scn.GetDSCard("pilot");
        var cannon = scn.GetDSCard("cannon");
        var north = scn.GetDSCard("north");
        var plains = scn.GetDSCard("plains");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        scn.MoveLocationToTable(north);
        scn.MoveLocationToTable(plains);
        scn.MoveCardsToLocation(plains, walker);
        scn.MoveCardsToLocation(north, luke, stormtrooper);
        scn.BoardAsPilot(walker, pilot);
        scn.AttachCardsTo(walker, cannon);
        scn.DSActivateForceCheat(3);
        scn.StartBattleAndSkipToWeaponsSegment(VirtualTableScenario.DS, north);
        int force = scn.GetDSForcePileCount();

        //test1: destiny 3 + 1 equals the ability of 4, which does not hit
        scn.PrepareDSDestiny(3);
        scn.DSUseCardAction(cannon, "Fire");
        scn.DSChooseCard(luke);
        scn.PassAllResponses();
        assertEquals(force - 2, scn.GetDSForcePileCount());
        assertFalse(luke.isHit()); //test1
    }

    @Test
    public void ATATCannonHitsCharacterWhenDestinyPlusOneExceedsDefenseValue() {
        var scn = GetScenario();
        var walker = scn.GetDSCard("walker");
        var pilot = scn.GetDSCard("pilot");
        var cannon = scn.GetDSCard("cannon");
        var north = scn.GetDSCard("north");
        var plains = scn.GetDSCard("plains");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        scn.MoveLocationToTable(north);
        scn.MoveLocationToTable(plains);
        scn.MoveCardsToLocation(plains, walker);
        scn.MoveCardsToLocation(north, luke, stormtrooper);
        scn.BoardAsPilot(walker, pilot);
        scn.AttachCardsTo(walker, cannon);
        scn.DSActivateForceCheat(3);
        scn.StartBattleAndSkipToWeaponsSegment(VirtualTableScenario.DS, north);

        scn.PrepareDSDestiny(4);
        scn.DSUseCardAction(cannon, "Fire");
        scn.DSChooseCard(luke);
        scn.PassAllResponses();
        assertTrue(luke.isHit());
    }

    @Test
    public void ATATCannonAddsTwoAgainstVehicle() {
        var scn = GetScenario();
        var walker = scn.GetDSCard("walker");
        var pilot = scn.GetDSCard("pilot");
        var cannon = scn.GetDSCard("cannon");
        var north = scn.GetDSCard("north");
        var speeder = scn.GetLSCard("speeder");
        var trooper = scn.GetLSCard("trooper");

        scn.StartGame();
        scn.MoveLocationToTable(north);
        scn.MoveCardsToLocation(north, walker, speeder);
        scn.BoardAsPilot(walker, pilot);
        scn.BoardAsPilot(speeder, trooper);
        scn.AttachCardsTo(walker, cannon);
        scn.DSActivateForceCheat(3);
        scn.StartBattleAndSkipToWeaponsSegment(VirtualTableScenario.DS, north);

        //test1: 3 + 2 exceeds a defense value of 4, 3 + 1 would not
        assertEquals(4, scn.GetDefense(speeder)); //test1
        scn.PrepareDSDestiny(3);
        scn.DSUseCardAction(cannon, "Fire");
        scn.DSChooseCard(speeder);
        scn.PassAllResponses();
        assertTrue(speeder.isHit()); //test1
    }
}
