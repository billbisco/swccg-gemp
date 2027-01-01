package com.gempukku.swccgo.cards.set106.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.ModelType;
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

/** Black Squadron TIE */
public class Card_106_010o_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146");
                }},
                new HashMap<>() {{
                    put("card", "106_10o");
                    put("deathstar", "2_143");
                    put("yavin", "1_296");
                    put("destroyer", "1_302");
                    put("vader", "1_168");
                    put("cannon", "2_158");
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
    public void BlackSquadronTIEPrintedStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Black Squadron TIE", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.RESTRICTED_3, card.getUniqueness());
        assertEquals(ExpansionSet.OTSD, card.getExpansionSet());
        assertEquals(Rarity.PM, card.getRarity());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(3, card.getManeuver(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.STARFIGHTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.STARSHIP);
            add(Icon.PREMIUM);
            add(Icon.PILOT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.NO_HYPERDRIVE);
            add(Keyword.BLACK_SQUADRON);
        }});
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.TIE_LN);
        }});
    }

    @Test
    public void BlackSquadronTIEPrintedDeploysTwoLessToDeathStarOrSameLocationAsVader() {
        assertEquals(4 - 2, GetCost("deathstar", false));
        assertEquals(4, GetCost("yavin", false));
        assertEquals(4 - 2, GetCost("yavin", true));
    }

    /** What Dark Side pays to deploy it to this system, with Vader aboard a Star Destroyer at Yavin 4 or not on table. */
    private int GetCost(String system, boolean withVader) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("deathstar"));
        scn.MoveLocationToTable(scn.GetDSCard("yavin"));
        scn.MoveCardsToLocation(scn.GetDSCard("yavin"), scn.GetDSCard("destroyer"));
        if (withVader)
            scn.BoardAsPassenger(scn.GetDSCard("destroyer"), scn.GetDSCard("vader"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.EnsureDSForcePile(6);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCardAndPassResponses(scn.GetDSCard("card"), scn.GetDSCard(system));
        return force - scn.GetDSForcePileCount();
    }

    @Test
    public void BlackSquadronTIEPrintedPermanentPilotProvidesAbilityOfTwoAndAddsTwoToPower() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("yavin"));
        scn.MoveCardsToLocation(scn.GetDSCard("yavin"), scn.GetDSCard("card"));
        assertEquals(1 + 2, scn.GetPower(scn.GetDSCard("card")));
        assertEquals(2, scn.GetDSAbilityAtLocation(scn.GetDSCard("yavin")));
    }

    /** It fires at an X-wing (defense value 4) with this destiny. */
    private boolean IsHit(int destiny) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("yavin"));
        scn.MoveCardsToLocation(scn.GetDSCard("yavin"), scn.GetDSCard("card"), scn.GetLSCard("xwing"));
        scn.AttachCardsTo(scn.GetDSCard("card"), scn.GetDSCard("cannon"));
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSCard("yavin"));
        scn.PrepareDSDestiny(destiny);
        scn.DSUseCardAction(scn.GetDSCard("cannon"), "Fire");
        scn.DSChooseCard(scn.GetLSCard("xwing"));
        scn.PassAllResponses();
        return scn.GetLSCard("xwing").isHit();
    }

    @Test
    public void BlackSquadronTIEPrintedAddsOneToItsWeaponDestinyDraws() {
        assertTrue(IsHit(4));
        assertFalse(IsHit(3));
    }
}
