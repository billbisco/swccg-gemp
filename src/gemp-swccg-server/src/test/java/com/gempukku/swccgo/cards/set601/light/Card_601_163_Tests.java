package com.gempukku.swccgo.cards.set601.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Mace Windu */
public class Card_601_163_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "601_163"); // Mace Windu
                    put("saber", "1_155"); // Jedi Lightsaber
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("boba", "13_59"); // Boba Fett, Bounty Hunter
                    put("vader", "1_168"); // Darth Vader
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void MaceWinduStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Mace Windu", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(6, card.getPower(), scn.epsilon);
        assertEquals(7, card.getAbility(), scn.epsilon);
        assertEquals(7, card.getDeployCost(), scn.epsilon);
        assertEquals(8, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.JEDI_MASTER);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.WARRIOR);
            add(Icon.CORUSCANT);
            add(Icon.EPISODE_I);
            add(Icon.JEDI_MASTER);
            add(Icon.LEGACY_BLOCK_5);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.JEDI_COUNCIL_MEMBER);
        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.MACE);
        }});
    }

    @Test
    public void MaceWinduIsImmuneToAllAttrition() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"));
        assertTrue(scn.IsImmuneToAttrition(scn.GetLSCard("card")));
    }

    @Test
    public void MaceWinduMayFireOneWeaponTwiceDuringBattle() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"), scn.GetDSCard("vader"));
        scn.AttachCardsTo(scn.GetLSCard("card"), scn.GetLSCard("saber"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        for (int i = 0; i < 2; i++) {
            scn.PrepareLSDestiny(0);
            scn.PrepareLSDestiny(0);
            scn.LSUseCardAction(scn.GetLSCard("saber"), "Fire");
            scn.LSChooseCard(scn.GetDSCard("vader"));
            scn.PassAllResponses();
            scn.DSPass();
        }
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("saber"), "Fire"));
    }

    /** Number of battle destiny draws of Dark Side with Boba Fett and a Stormtrooper against the given character. */
    private int GetBobaFettsBattleDestinyDraws(VirtualTableScenario scn, PhysicalCardImpl opponent) {
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), opponent, scn.GetDSFiller(1));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("boba"));
        scn.LSInitiateBattle(scn.GetDSStartingLocation());
        return scn.GetDSBattleDestinyCount();
    }

    @Test
    public void MaceWinduKeepsBobaFettFromAddingBattleDestinyHere() {
        var scn = GetScenario();
        scn.StartGame();
        assertEquals(1, GetBobaFettsBattleDestinyDraws(scn, scn.GetLSCard("card")));
    }

    @Test
    public void MaceWinduLeavesBobaFettsBattleDestinyAloneWhenNotHere() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("card"));
        assertEquals(1 + 1, GetBobaFettsBattleDestinyDraws(scn, scn.GetLSCard("luke")));
    }
}
