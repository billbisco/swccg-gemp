package com.gempukku.swccgo.cards.set7.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.*;

public class Card_7_189_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("trooper", "1_28");
                    put("nightfall", "1_56");
                    put("tatooine", "1_127");
                }},
                new HashMap<>() {{
                    put("makurth", "7_189");
                    put("vader", "1_168");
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
    public void MakurthStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("makurth").getBlueprint();

        assertEquals("Makurth", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(2, card.getForfeit(), scn.epsilon);
        assertEquals(Species.MAKURTH, card.getSpecies());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.ALIEN);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BODYGUARD);
        }});
    }

    /** Battle at Marketplace with a destiny of 3 on top of Dark Side's Reserve Deck. The Makurth 'screams'. */
    private void Scream(VirtualTableScenario scn, boolean darkSideInitiates, int cost) {
        var luke = scn.GetLSCard("luke");
        var makurth = scn.GetDSCard("makurth");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), makurth, luke);
        scn.EnsureDSForcePile(3);
        if (darkSideInitiates) {
            scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        } else {
            scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
            scn.LSPass();
        }
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(makurth, "'Scream'");
        scn.PassAllResponses();
        assertEquals(cost, force - scn.GetDSForcePileCount());
    }

    @Test
    public void MakurthScreamAddsOneDestinyToTotalPowerOncePerBattleForOneForceIfYouInitiated() {
        var scn = GetScenario();
        var makurth = scn.GetDSCard("makurth");
        //test1: once per battle
        //test2: power 2 + 3
        Scream(scn, true, 1);
        scn.LSPass();
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
        assertFalse(scn.DSCardActionAvailable(makurth)); //test1
        scn.PrepareDSDestiny(3);
        scn.SkipToPowerSegment();
        scn.PassDestinyDrawResponses();
        assertEquals(2 + 3, scn.GetDSTotalPower()); //test2
    }

    @Test
    public void MakurthScreamCostsTwoForceIfOpponentInitiated() {
        var scn = GetScenario();
        Scream(scn, false, 2);
    }

    @Test
    public void MakurthIsImmuneToAttritionLessThanFourUnderNighttimeConditions() {
        var scn = GetScenario();
        var nightfall = scn.GetLSCard("nightfall");
        var tatooine = scn.GetLSCard("tatooine");
        var makurth = scn.GetDSCard("makurth");

        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), makurth);
        assertEquals(0, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), makurth), scn.epsilon);
        scn.AttachCardsTo(tatooine, nightfall);
        assertTrue(scn.IsNighttimeAt(scn.GetDSStartingLocation()));
        assertEquals(4, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), makurth), scn.epsilon);
    }
}
