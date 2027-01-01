package com.gempukku.swccgo.cards.set223.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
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

/** Quantum Storm */
public class Card_223_044_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "223_44"); // Quantum Storm
                    put("hoth", "3_55"); // Hoth
                    put("ridge", "3_62"); // North Ridge
                    put("trooper", "1_28"); // Rebel Trooper
                    put("blaster", "1_152"); // Blaster
                    put("cannon", "3_75"); // Golan Laser Battery
                }},
                new HashMap<>() {{
                    put("devastator", "1_301"); // Devastator
                    put("vader", "1_168"); // Darth Vader
                    put("stormtrooper", "1_194"); // Stormtrooper
                    put("atat", "3_155"); // Blizzard 2
                    put("atatcannon", "3_158"); // AT AT Cannon
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void QuantumStormStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Quantum Storm", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(4, card.getArmor(), scn.epsilon);
        assertEquals(4, card.getHyperspeed(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.CAPITAL, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.NAV_COMPUTER);
            add(Icon.PILOT);
            add(Icon.SCOMP_LINK);
            add(Icon.STARSHIP);
            add(Icon.VIRTUAL_SET_23);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.MEDIUM_TRANSPORT);
            add(Keyword.SHIP_DOCKING_CAPABILITY);
        }});
    }

    @Test
    public void QuantumStormYourWeaponsOnHothFireForFree() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("hoth"));
        scn.MoveLocationToTable(scn.GetLSCard("ridge"));
        scn.MoveCardsToLocation(scn.GetLSCard("hoth"), scn.GetLSCard("card"));
        scn.MoveCardsToLocation(scn.GetLSCard("ridge"), scn.GetLSCard("trooper"), scn.GetDSCard("stormtrooper"));
        scn.AttachCardsTo(scn.GetLSCard("trooper"), scn.GetLSCard("blaster"));
        scn.StartBattleAndSkipToWeaponsSegment(VirtualTableScenario.LS, scn.GetLSCard("ridge"));
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(scn.GetLSCard("blaster"), "Fire");
        scn.LSChooseCard(scn.GetDSCard("stormtrooper"));
        scn.PassAllResponses();
        assertEquals(force, scn.GetLSForcePileCount());
    }

    private VirtualTableScenario GetBattle(boolean yourCannon) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("hoth"));
        scn.MoveLocationToTable(scn.GetLSCard("ridge"));
        scn.MoveCardsToLocation(scn.GetLSCard("hoth"), scn.GetLSCard("card"), scn.GetDSCard("devastator"));
        scn.BoardAsPilot(scn.GetDSCard("devastator"), scn.GetDSCard("vader"));
        scn.MoveCardsToLocation(scn.GetLSCard("ridge"), scn.GetDSCard("atat"));
        scn.AttachCardsTo(scn.GetDSCard("atat"), scn.GetDSCard("atatcannon"));
        if (yourCannon)
            scn.MoveCardsToLocation(scn.GetLSCard("ridge"), scn.GetLSCard("cannon"));
        scn.StartBattleAndSkipToWeaponsSegment(VirtualTableScenario.LS, scn.GetLSCard("hoth"));
        return scn;
    }

    @Test
    public void QuantumStormMayCancelGameTextOfCharacterHereDuringBattleOnlyIfYourHothCannonAtRelatedSite() {
        var scn = GetBattle(true);
        scn.LSUseCardAction(scn.GetLSCard("card"), "Cancel game text");
        scn.LSChooseCard(scn.GetDSCard("vader"));
        scn.PassAllResponses();
        assertTrue(scn.GetDSCard("vader").isGameTextCanceled());
        scn = GetBattle(false);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card"), "Cancel game text"));
    }
}
