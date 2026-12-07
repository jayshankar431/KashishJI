export interface NeetChapterSpec {
  id: string;
  name: string;
  classLevel: 11 | 12;
  subjectArea?: 'Botany' | 'Zoology';
}

export const ALL_CHAPTERS_OPTION: NeetChapterSpec = {
  id: 'all',
  name: 'All Chapters (Full Syllabus)',
  classLevel: 11,
};

export const NEET_PHYSICS_CHAPTERS: NeetChapterSpec[] = [
  // Class 11 NCERT Rationalised
  { id: 'phy_11_units', name: 'Units and Measurements', classLevel: 11 },
  { id: 'phy_11_motion_1d', name: 'Motion in a Straight Line', classLevel: 11 },
  { id: 'phy_11_motion_2d', name: 'Motion in a Plane', classLevel: 11 },
  { id: 'phy_11_laws', name: 'Laws of Motion', classLevel: 11 },
  { id: 'phy_11_wep', name: 'Work, Energy and Power', classLevel: 11 },
  { id: 'phy_11_rotational', name: 'System of Particles & Rotational Motion', classLevel: 11 },
  { id: 'phy_11_gravitation', name: 'Gravitation', classLevel: 11 },
  { id: 'phy_11_solids', name: 'Mechanical Properties of Solids', classLevel: 11 },
  { id: 'phy_11_fluids', name: 'Mechanical Properties of Fluids', classLevel: 11 },
  { id: 'phy_11_thermal', name: 'Thermal Properties of Matter', classLevel: 11 },
  { id: 'phy_11_thermo', name: 'Thermodynamics', classLevel: 11 },
  { id: 'phy_11_ktg', name: 'Kinetic Theory of Gases', classLevel: 11 },
  { id: 'phy_11_oscillations', name: 'Oscillations', classLevel: 11 },
  { id: 'phy_11_waves', name: 'Waves', classLevel: 11 },
  // Class 12 NCERT Rationalised
  { id: 'phy_12_charges', name: 'Electric Charges and Fields', classLevel: 12 },
  { id: 'phy_12_potential', name: 'Electrostatic Potential & Capacitance', classLevel: 12 },
  { id: 'phy_12_current', name: 'Current Electricity', classLevel: 12 },
  { id: 'phy_12_magnetism', name: 'Moving Charges and Magnetism', classLevel: 12 },
  { id: 'phy_12_mag_matter', name: 'Magnetism and Matter', classLevel: 12 },
  { id: 'phy_12_emi', name: 'Electromagnetic Induction', classLevel: 12 },
  { id: 'phy_12_ac', name: 'Alternating Current', classLevel: 12 },
  { id: 'phy_12_em_waves', name: 'Electromagnetic Waves', classLevel: 12 },
  { id: 'phy_12_ray_optics', name: 'Ray Optics & Optical Instruments', classLevel: 12 },
  { id: 'phy_12_wave_optics', name: 'Wave Optics', classLevel: 12 },
  { id: 'phy_12_dual_nature', name: 'Dual Nature of Radiation & Matter', classLevel: 12 },
  { id: 'phy_12_atoms', name: 'Atoms', classLevel: 12 },
  { id: 'phy_12_nuclei', name: 'Nuclei', classLevel: 12 },
  { id: 'phy_12_semiconductors', name: 'Semiconductor Electronics', classLevel: 12 },
];

export const NEET_CHEMISTRY_CHAPTERS: NeetChapterSpec[] = [
  // Class 11 NCERT Rationalised
  { id: 'chem_11_mole', name: 'Some Basic Concepts of Chemistry', classLevel: 11 },
  { id: 'chem_11_atom', name: 'Structure of Atom', classLevel: 11 },
  { id: 'chem_11_periodic', name: 'Classification of Elements & Periodicity', classLevel: 11 },
  { id: 'chem_11_bonding', name: 'Chemical Bonding & Molecular Structure', classLevel: 11 },
  { id: 'chem_11_thermo', name: 'Chemical Thermodynamics', classLevel: 11 },
  { id: 'chem_11_equilibrium', name: 'Equilibrium', classLevel: 11 },
  { id: 'chem_11_redox', name: 'Redox Reactions', classLevel: 11 },
  { id: 'chem_11_goc', name: 'Organic Chemistry: Basic Principles & Techniques', classLevel: 11 },
  { id: 'chem_11_hydrocarbons', name: 'Hydrocarbons', classLevel: 11 },
  // Class 12 NCERT Rationalised
  { id: 'chem_12_solutions', name: 'Solutions', classLevel: 12 },
  { id: 'chem_12_electrochem', name: 'Electrochemistry', classLevel: 12 },
  { id: 'chem_12_kinetics', name: 'Chemical Kinetics', classLevel: 12 },
  { id: 'chem_12_pblock', name: 'p-Block Elements (NEET Syllabus)', classLevel: 12 },
  { id: 'chem_12_dfblock', name: 'The d- and f-Block Elements', classLevel: 12 },
  { id: 'chem_12_coordination', name: 'Coordination Compounds', classLevel: 12 },
  { id: 'chem_12_haloalkanes', name: 'Haloalkanes and Haloarenes', classLevel: 12 },
  { id: 'chem_12_alcohols', name: 'Alcohols, Phenols and Ethers', classLevel: 12 },
  { id: 'chem_12_aldehydes', name: 'Aldehydes, Ketones & Carboxylic Acids', classLevel: 12 },
  { id: 'chem_12_amines', name: 'Amines', classLevel: 12 },
  { id: 'chem_12_biomolecules', name: 'Biomolecules', classLevel: 12 },
];

export const NEET_BOTANY_CHAPTERS: NeetChapterSpec[] = [
  // Class 11 NCERT Rationalised
  { id: 'bot_11_living', name: 'The Living World', classLevel: 11, subjectArea: 'Botany' },
  { id: 'bot_11_classification', name: 'Biological Classification', classLevel: 11, subjectArea: 'Botany' },
  { id: 'bot_11_plant_kingdom', name: 'Plant Kingdom', classLevel: 11, subjectArea: 'Botany' },
  { id: 'bot_11_morphology', name: 'Morphology of Flowering Plants', classLevel: 11, subjectArea: 'Botany' },
  { id: 'bot_11_anatomy', name: 'Anatomy of Flowering Plants', classLevel: 11, subjectArea: 'Botany' },
  { id: 'bot_11_cell', name: 'Cell: The Unit of Life', classLevel: 11, subjectArea: 'Botany' },
  { id: 'bot_11_cell_cycle', name: 'Cell Cycle and Cell Division', classLevel: 11, subjectArea: 'Botany' },
  { id: 'bot_11_photosynthesis', name: 'Photosynthesis in Higher Plants', classLevel: 11, subjectArea: 'Botany' },
  { id: 'bot_11_respiration', name: 'Respiration in Plants', classLevel: 11, subjectArea: 'Botany' },
  { id: 'bot_11_growth', name: 'Plant Growth and Development', classLevel: 11, subjectArea: 'Botany' },
  // Class 12 NCERT Rationalised
  { id: 'bot_12_flowering_repro', name: 'Sexual Reproduction in Flowering Plants', classLevel: 12, subjectArea: 'Botany' },
  { id: 'bot_12_inheritance', name: 'Principles of Inheritance and Variation', classLevel: 12, subjectArea: 'Botany' },
  { id: 'bot_12_molecular', name: 'Molecular Basis of Inheritance', classLevel: 12, subjectArea: 'Botany' },
  { id: 'bot_12_microbes', name: 'Microbes in Human Welfare', classLevel: 12, subjectArea: 'Botany' },
  { id: 'bot_12_organisms', name: 'Organisms and Populations', classLevel: 12, subjectArea: 'Botany' },
  { id: 'bot_12_ecosystem', name: 'Ecosystem', classLevel: 12, subjectArea: 'Botany' },
  { id: 'bot_12_biodiversity', name: 'Biodiversity and Conservation', classLevel: 12, subjectArea: 'Botany' },
];

export const NEET_ZOOLOGY_CHAPTERS: NeetChapterSpec[] = [
  // Class 11 NCERT Rationalised
  { id: 'zoo_11_animal_kingdom', name: 'Animal Kingdom', classLevel: 11, subjectArea: 'Zoology' },
  { id: 'zoo_11_structural', name: 'Structural Organisation in Animals', classLevel: 11, subjectArea: 'Zoology' },
  { id: 'zoo_11_biomolecules', name: 'Biomolecules', classLevel: 11, subjectArea: 'Zoology' },
  { id: 'zoo_11_breathing', name: 'Breathing and Exchange of Gases', classLevel: 11, subjectArea: 'Zoology' },
  { id: 'zoo_11_circulation', name: 'Body Fluids and Circulation', classLevel: 11, subjectArea: 'Zoology' },
  { id: 'zoo_11_excretory', name: 'Excretory Products & Elimination', classLevel: 11, subjectArea: 'Zoology' },
  { id: 'zoo_11_locomotion', name: 'Locomotion and Movement', classLevel: 11, subjectArea: 'Zoology' },
  { id: 'zoo_11_neural', name: 'Neural Control and Coordination', classLevel: 11, subjectArea: 'Zoology' },
  { id: 'zoo_11_chemical', name: 'Chemical Coordination and Integration', classLevel: 11, subjectArea: 'Zoology' },
  // Class 12 NCERT Rationalised
  { id: 'zoo_12_human_repro', name: 'Human Reproduction', classLevel: 12, subjectArea: 'Zoology' },
  { id: 'zoo_12_repro_health', name: 'Reproductive Health', classLevel: 12, subjectArea: 'Zoology' },
  { id: 'zoo_12_evolution', name: 'Evolution', classLevel: 12, subjectArea: 'Zoology' },
  { id: 'zoo_12_health_disease', name: 'Human Health and Disease', classLevel: 12, subjectArea: 'Zoology' },
  { id: 'zoo_12_biotech_prin', name: 'Biotechnology: Principles & Processes', classLevel: 12, subjectArea: 'Zoology' },
  { id: 'zoo_12_biotech_app', name: 'Biotechnology and Its Applications', classLevel: 12, subjectArea: 'Zoology' },
];

export function getChaptersForSubject(subjectId: string): NeetChapterSpec[] {
  switch (subjectId) {
    case 'physics':
      return NEET_PHYSICS_CHAPTERS;
    case 'chemistry':
      return NEET_CHEMISTRY_CHAPTERS;
    case 'botany':
      return NEET_BOTANY_CHAPTERS;
    case 'zoology':
      return NEET_ZOOLOGY_CHAPTERS;
    case 'complete_biology':
      return [...NEET_BOTANY_CHAPTERS, ...NEET_ZOOLOGY_CHAPTERS];
    default:
      return [];
  }
}
