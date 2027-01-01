package com.gempukku.swccgo.cards.set3.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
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

/** Rogue Gunner */
public class Card_3_017_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("gunner", "3_17");
                    put("gunner2", "3_17");
                    put("han", "1_11");
                    put("corvette", "1_140");
                    put("corvette2", "1_140");
                    put("cannon", "1_159");
                }},
                new HashMap<>() {{
                    put("devastator", "1_301");
                }},
                20, 20,
                StartingSetup.DefaultLSSpaceSystem, StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void RogueGunnerStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("gunner").getBlueprint();

        assertEquals("Rogue Gunner", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(1, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(1, card.getDeployCost(), VirtualTableScenario.epsilon);
        assertEquals(1, card.getPower(), VirtualTableScenario.epsilon);
        assertEquals(1, card.getAbility(), VirtualTableScenario.epsilon);
        assertEquals(1, card.getForfeit(), VirtualTableScenario.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REBEL);
            add(Icon.HOTH);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>() {{
            add(Keyword.GUNNER);
            add(Keyword.ROGUE_SQUADRON);
        }});
    }

    /** Whether the corvette's Quad Laser Cannon hits the Devastator with a destiny that is the given number below its armor. */
    private boolean HitsDevastator(int destinyBelowArmor, boolean gunnerAboard, boolean secondGunnerAboard, boolean secondGunnerOnOtherStarship) {
        var scn = GetScenario();
        var system = scn.GetDSStartingLocation();
        var corvette = scn.GetLSCard("corvette");
        var corvette2 = scn.GetLSCard("corvette2");
        var cannon = scn.GetLSCard("cannon");
        var devastator = scn.GetDSCard("devastator");
        scn.StartGame();
        scn.MoveCardsToLocation(system, corvette, corvette2, devastator);
        scn.BoardAsPilot(corvette, scn.GetLSCard("han"));
        scn.AttachCardsTo(corvette, cannon);
        if (secondGunnerOnOtherStarship) scn.BoardAsPassenger(corvette2, scn.GetLSCard("gunner2"));
        if (gunnerAboard) scn.BoardAsPassenger(corvette, scn.GetLSCard("gunner"));
        if (secondGunnerAboard) scn.BoardAsPassenger(corvette, scn.GetLSCard("gunner2"));
        scn.LSActivateForceCheat(3);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(system);
        scn.PassAllResponses();
        scn.PrepareLSDestiny(scn.GetArmor(devastator) - destinyBelowArmor);
        scn.LSUseCardAction(cannon);
        scn.LSChooseCard(devastator);
        scn.PassAllResponses();
        return devastator.isHit();
    }

    @Test
    public void RogueGunnerAddsOneToWeaponDestinyOfStarshipHeIsAboardAsPassenger() {
        assertTrue(HitsDevastator(0, true, false, false));
        assertFalse(HitsDevastator(1, true, false, false));
        assertFalse(HitsDevastator(0, false, false, false));
        assertFalse(HitsDevastator(0, false, false, true));
    }

    @Test
    public void RogueGunnerIsNotCumulative() {
        assertFalse(HitsDevastator(1, true, true, false));
        assertTrue(HitsDevastator(0, true, true, false));
    }

    @Test
    public void RogueGunnerAddsToHisStarshipEvenIfAnotherIsAboardAnotherStarship() {
        assertTrue(HitsDevastator(0, true, false, true));
    }
}
