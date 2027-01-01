package com.gempukku.swccgo.cards.set14.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_14_062_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("blaster", "14_62");
                    put("queen", "14_25");
                    put("luke", "1_19");
                    put("perimeter", "3_56");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("wampa", "3_93");
                    put("walker", "104_5");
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
    public void AmidalasBlasterStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("blaster").getBlueprint();

        assertEquals("Amidala's Blaster", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.THEED_PALACE, card.getExpansionSet());
        assertEquals(6, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.CHARACTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.THEED_PALACE);
            add(Icon.EPISODE_I);
            add(Icon.WEAPON);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BLASTER);
        }});
    }

    @Test
    public void AmidalasBlasterDeploysOnAmidala() {
        var scn = GetScenario();
        var blaster = scn.GetLSCard("blaster");
        var queen = scn.GetLSCard("queen");
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), queen, luke);
        scn.MoveCardsToLSHand(blaster);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(blaster);
        assertTrue(scn.LSHasCardChoiceAvailable(queen));
        assertFalse(scn.LSHasCardChoiceAvailable(luke));
    }

    /** Amidala fires at Vader (defense value 6) for free. */
    private void FireAtVader(VirtualTableScenario scn, int destiny) {
        var blaster = scn.GetLSCard("blaster");
        var queen = scn.GetLSCard("queen");
        var vader = scn.GetDSCard("vader");
        var walker = scn.GetDSCard("walker");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), queen, vader, walker);
        scn.AttachCardsTo(queen, blaster);
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.PrepareLSDestiny(destiny);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(blaster);
        assertTrue(scn.LSHasCardChoiceAvailable(vader));
        assertTrue(scn.LSHasCardChoiceNotAvailable(walker));
        scn.LSChooseCard(vader);
        scn.PassAllResponses();
        assertEquals(force, scn.GetLSForcePileCount());
    }

    @Test
    public void AmidalasBlasterMakesCharacterPowerAndForfeitZeroIfDestinyIsMoreThanDefenseValue() {
        var scn = GetScenario();
        var vader = scn.GetDSCard("vader");
        //test1: 7 > 6; not 'hit'
        FireAtVader(scn, 7);
        assertEquals(0, scn.GetPower(vader)); //test1
        assertEquals(0, scn.GetForfeit(vader));
        assertFalse(vader.isHit());
    }

    @Test
    public void AmidalasBlasterDoesNothingToCharacterIfDestinyIsEqualToDefenseValue() {
        var scn = GetScenario();
        var vader = scn.GetDSCard("vader");

        FireAtVader(scn, 6);
        assertEquals(6, scn.GetPower(vader));
        assertEquals(8, scn.GetForfeit(vader));
    }

    /** Amidala is attacked by the Wampa (defense value 3) and fires at it. */
    private void FireAtWampa(VirtualTableScenario scn, int destiny) {
        var blaster = scn.GetLSCard("blaster");
        var queen = scn.GetLSCard("queen");
        var perimeter = scn.GetLSCard("perimeter");
        var wampa = scn.GetDSCard("wampa");
        scn.StartGame();
        scn.MoveLocationToTable(perimeter);
        scn.MoveCardsToLocation(perimeter, queen, wampa);
        scn.AttachCardsTo(queen, blaster);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSUseCardAction(wampa, "attack");
        scn.PassAllResponses();
        scn.DSPass();
        scn.PrepareLSDestiny(destiny);
        scn.LSUseCardAction(blaster);
        scn.LSChooseCard(wampa);
        scn.PassAllResponses();
    }

    @Test
    public void AmidalasBlasterMakesCreatureLostIfDestinyPlusTwoIsMoreThanDefenseValue() {
        var scn = GetScenario();
        var wampa = scn.GetDSCard("wampa");
        //test1: 2 + 2 > 3
        //test2: 1 + 2 = 3
        FireAtWampa(scn, 2);
        assertInZone(Zone.TOP_OF_LOST_PILE, wampa); //test1
        var other = GetScenario();
        FireAtWampa(other, 1);
        assertNotEquals(Zone.TOP_OF_LOST_PILE, other.GetDSCard("wampa").getZone()); //test2
    }
}
