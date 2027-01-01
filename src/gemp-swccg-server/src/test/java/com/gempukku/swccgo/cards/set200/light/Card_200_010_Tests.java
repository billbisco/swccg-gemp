package com.gempukku.swccgo.cards.set200.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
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

/** Derek 'Hobbie' Klivian */
public class Card_200_010_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "200_10");
                    put("xwing", "1_146");
                    put("ywing", "1_147");
                    put("yavin", "1_135");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("guard", "1_194");
                    put("tie", "1_304");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void DerekHobbieKlivianVStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Derek 'Hobbie' Klivian", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_0, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        assertTrue(card.hasVirtualSuffix());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REBEL);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.PERMANENT_WEAPON);
            add(Icon.HOTH);
            add(Icon.VIRTUAL_SET_0);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.ROGUE_SQUADRON);
        }});
    }

    @Test
    public void DerekHobbieKlivianVAddsTwoToPowerOfAnythingHePilotsAndDrawsBattleDestinyWhilePilotingXWing() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("yavin"));
        scn.MoveCardsToLocation(scn.GetLSCard("yavin"), scn.GetLSCard("xwing"), scn.GetLSCard("ywing"));
        scn.BoardAsPilot(scn.GetLSCard("ywing"), scn.GetLSCard("card"));
        assertEquals(2 + 2, scn.GetPower(scn.GetLSCard("ywing")));
        scn.BoardAsPilot(scn.GetLSCard("xwing"), scn.GetLSCard("card"));
        assertEquals(3 + 2, scn.GetPower(scn.GetLSCard("xwing")));
        assertEquals(1, GetDestinies(true));
        assertEquals(0, GetDestinies(false));
    }

    /** Hobbie, alone and of ability 2, battles a TIE fighter in an X-wing or a Y-wing. */
    private int GetDestinies(boolean inXWing) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("yavin"));
        var starfighter = inXWing ? scn.GetLSCard("xwing") : scn.GetLSCard("ywing");
        scn.MoveCardsToLocation(scn.GetLSCard("yavin"), starfighter, scn.GetDSCard("tie"));
        scn.BoardAsPilot(starfighter, scn.GetLSCard("card"));
        scn.BoardAsPilot(scn.GetDSCard("tie"), scn.GetDSCard("vader"));
        scn.StartBattleAndSkipToWeaponsSegment(scn.GetLSCard("yavin"));
        return scn.game().getModifiersQuerying().getNumBattleDestinyDraws(scn.game().getGameState(), scn.LS, false, false);
    }

    /** Hobbie fires his Rogue Blaster at Darth Vader (defense value 6) for free with this destiny. */
    private VirtualTableScenario GetShot(int destiny) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"), scn.GetLSCard("trooper"), scn.GetDSCard("vader"), scn.GetDSCard("guard"));
        scn.StartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.PrepareLSDestiny(destiny);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(scn.GetLSCard("card"), "Fire");
        scn.LSChooseCard(scn.GetDSCard("vader"));
        scn.PassAllResponses();
        assertEquals(force, scn.GetLSForcePileCount());
        return scn;
    }

    @Test
    public void DerekHobbieKlivianVPermanentWeaponHitsAndMakesForfeitZeroIfDestinyPlusOneExceedsDefenseValue() {
        var scn = GetShot(6);
        assertTrue(scn.GetDSCard("vader").isHit());
        assertEquals(0, scn.GetForfeit(scn.GetDSCard("vader")));
        assertFalse(GetShot(5).GetDSCard("vader").isHit());
    }
}
