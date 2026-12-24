package com.gempukku.swccgo.cards.set7.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.*;

public class Card_7_180_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("lsone", "1_71");
                }},
                new HashMap<>() {{
                    put("iasa", "7_180");
                    put("jawa", "1_182");
                    put("jawablaster", "2_159");
                    put("blaster", "1_317");
                    put("sabacc", "6_153");
                    put("four", "2_159");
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
    public void IasaTheTraitorOfJawaCanyonStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("iasa").getBlueprint();

        assertEquals("Iasa, The Traitor Of Jawa Canyon", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(2, card.getForfeit(), scn.epsilon);
        assertEquals(Species.JAWA, card.getSpecies());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.WARRIOR);
            add(Icon.ALIEN);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void IasaTheTraitorOfJawaCanyonDeploysOnlyOnTatooine() {
        var scn = GetScenario();
        var iasa = scn.GetDSCard("iasa");

        scn.StartGame();
        scn.MoveCardsToDSHand(iasa);
        scn.EnsureDSForcePile(4);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(iasa);
        assertTrue(scn.DSHasCardChoiceAvailable(scn.GetDSStartingLocation()));
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetLSStartingLocation()));
    }

    /** The character fires the weapon at Luke (defense value 4) with a destiny of 4. */
    private boolean LukeIsHit(VirtualTableScenario scn, String character, String weapon) {
        var luke = scn.GetLSCard("luke");
        var vader = scn.GetDSCard("vader");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard(character), vader, luke);
        scn.AttachCardsTo(scn.GetDSCard(character), scn.GetDSCard(weapon));
        scn.EnsureDSForcePile(3);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.PrepareDSDestiny(4);
        scn.DSUseCardAction(scn.GetDSCard(weapon));
        scn.DSChooseCard(luke);
        scn.PassAllResponses();
        return luke.isHit();
    }

    @Test
    public void IasaTheTraitorOfJawaCanyonSubtractsThreeFromDefenseValueWhenFiringJawaWeapon() {
        var scn = GetScenario();
        //test1: Jawa Blaster: 4 - 1 > 4 - 3
        //test2: fired by another Jawa: 4 - 1 against 4
        //test3: Imperial Blaster is no Jawa weapon: 4 against 4
        assertTrue(LukeIsHit(scn, "iasa", "jawablaster")); //test1
        assertFalse(LukeIsHit(GetScenario(), "jawa", "jawablaster")); //test2
        assertFalse(LukeIsHit(GetScenario(), "iasa", "blaster")); //test3
    }

    /** Dark Side plays Dune Sea Sabacc; no further cards are drawn. */
    private void PlaySabacc(VirtualTableScenario scn, PhysicalCardImpl player) {
        var sabacc = scn.GetDSCard("sabacc");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), player);
        scn.MoveCardsToDSHand(sabacc);
        scn.SkipToPhase(Phase.CONTROL);
        scn.PrepareDSDestiny(4);
        scn.PrepareDSDestiny(5);
        scn.PrepareLSDestiny(1);
        scn.PrepareLSDestiny(2);
        scn.DSPlayCard(sabacc);
        scn.DSChooseCard(player);
        scn.PassAllResponses();
        scn.LSChooseNo();
        scn.DSChooseNo();
    }

    @Test
    public void IasaTheTraitorOfJawaCanyonMayAddOneToTotalWhenPlayingDuneSeaSabacc() {
        var scn = GetScenario();
        var iasa = scn.GetDSCard("iasa");

        PlaySabacc(scn, iasa);
        scn.LSPass();
        assertEquals(9, scn.GetDSSabaccTotal());
        scn.DSUseCardAction(iasa, "Add 1 to Sabacc total");
        assertEquals(10, scn.GetDSSabaccTotal());
    }

    @Test
    public void IasaTheTraitorOfJawaCanyonMaySubtractOneFromTotalWhenPlayingDuneSeaSabacc() {
        var scn = GetScenario();
        var iasa = scn.GetDSCard("iasa");

        PlaySabacc(scn, iasa);
        scn.LSPass();
        scn.DSUseCardAction(iasa, "Subtract 1 from Sabacc total");
        assertEquals(8, scn.GetDSSabaccTotal());
    }
}
